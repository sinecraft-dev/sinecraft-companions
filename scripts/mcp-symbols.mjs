#!/usr/bin/env node
/**
 * Project symbol index over MCP.
 * Scans source files for functions, methods, classes, components, types and routes,
 * stores them under .agents/index/symbols.json, and answers lookup tools.
 *
 * Usage:
 *   node scripts/mcp-symbols.mjs                       MCP stdio server
 *   node scripts/mcp-symbols.mjs index [root ...]      Rebuild the index
 *   node scripts/mcp-symbols.mjs search <query> [kind] Query the index
 */
import fs from 'node:fs';
import path from 'node:path';
import readline from 'node:readline';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const STORE = path.join(ROOT, '.agents', 'index', 'symbols.json');
const PROTOCOL = '2024-11-05';
const SKIP = new Set(['.git', 'node_modules', 'dist', 'build', 'out', 'vendor', '.agents', '.vscode', '.claude']);
const LANGS = {
    '.ts': 'typescript', '.tsx': 'typescript', '.js': 'javascript', '.jsx': 'javascript',
    '.mjs': 'javascript', '.cjs': 'javascript', '.vue': 'vue', '.py': 'python',
    '.go': 'go', '.rs': 'rust', '.cs': 'csharp', '.java': 'java', '.kt': 'kotlin',
    '.kts': 'kotlin', '.swift': 'swift', '.php': 'php',
};
const KEYWORDS = new Set(['if', 'for', 'while', 'switch', 'catch', 'return', 'function',
    'constructor', 'do', 'else', 'try', 'new', 'delete', 'typeof', 'await', 'yield', 'case', 'with']);

function walk(dir, out) {
    let entries;
    try { entries = fs.readdirSync(dir, { withFileTypes: true }); } catch { return out; }
    for (const entry of entries) {
        if (SKIP.has(entry.name)) continue;
        const full = path.join(dir, entry.name);
        if (entry.isDirectory()) walk(full, out);
        else if (LANGS[path.extname(entry.name).toLowerCase()]) out.push(full);
    }
    return out;
}

function push(items, line, no, name, kind, container) {
    if (!name || KEYWORDS.has(name)) return;
    items.push({ name, kind, container: container || null, line: no, signature: line.trim() });
}

function extractJs(text, ui) {
    const items = [];
    let cls = null;
    const kindOf = (name, fallback) => (ui && /^[A-Z]/.test(name) ? 'component' : fallback);
    text.split(/\r?\n/).forEach((line, index) => {
        const no = index + 1;
        let m;
        if ((m = /^\s*(?:export\s+)?(?:default\s+)?(?:abstract\s+)?class\s+([A-Za-z_$][\w$]*)/.exec(line))) {
            cls = m[1];
            push(items, line, no, m[1], kindOf(m[1], 'class'));
            return;
        }
        if ((m = /^\s*(?:export\s+)?(?:default\s+)?(?:async\s+)?function\s*\*?\s*([A-Za-z_$][\w$]*)\s*\(/.exec(line))) {
            push(items, line, no, m[1], kindOf(m[1], 'function'));
            return;
        }
        if ((m = /^\s*(?:export\s+)?(?:const|let|var)\s+([A-Za-z_$][\w$]*)\s*(?::[^=]+)?=\s*(?:async\s*)?(?:function\b|\([^)]*\)\s*=>|[A-Za-z_$][\w$]*\s*=>)/.exec(line))) {
            push(items, line, no, m[1], kindOf(m[1], 'function'));
            return;
        }
        if ((m = /^\s*(?:export\s+)?interface\s+([A-Za-z_$][\w$]*)/.exec(line))) { push(items, line, no, m[1], 'interface'); return; }
        if ((m = /^\s*(?:export\s+)?type\s+([A-Za-z_$][\w$]*)/.exec(line))) { push(items, line, no, m[1], 'type'); return; }
        if ((m = /^\s*(?:export\s+)?(?:const\s+)?enum\s+([A-Za-z_$][\w$]*)/.exec(line))) { push(items, line, no, m[1], 'enum'); return; }
        if (cls && /^\s{2,}/.test(line) && (m = /^\s+(?:static\s+|async\s+|public\s+|private\s+|protected\s+|readonly\s+|get\s+|set\s+)*([A-Za-z_$][\w$]*)\s*\([^)]*\)\s*(?::[^{;]+)?\{/.exec(line))) {
            push(items, line, no, m[1], 'method', cls);
        }
    });
    for (const m of text.matchAll(/\b(?:app|router|server)\.(get|post|put|patch|delete)\s*\(\s*['"`]([^'"`]+)['"`]/g)) {
        items.push({ name: `${m[1].toUpperCase()} ${m[2]}`, kind: 'route', container: null, line: lineOf(text, m.index), signature: m[0].trim() });
    }
    return items;
}

function extractPython(text) {
    const items = [];
    let cls = null;
    text.split(/\r?\n/).forEach((line, index) => {
        const no = index + 1;
        let m;
        if ((m = /^(\s*)class\s+([A-Za-z_]\w*)/.exec(line))) { cls = m[2]; push(items, line, no, m[2], 'class'); return; }
        if ((m = /^(\s*)def\s+([A-Za-z_]\w*)\s*\(/.exec(line))) push(items, line, no, m[2], m[1] ? 'method' : 'function', m[1] ? cls : null);
    });
    for (const m of text.matchAll(/@(?:app|router)\.(get|post|put|patch|delete)\(\s*['"]([^'"]+)['"]/g)) {
        items.push({ name: `${m[1].toUpperCase()} ${m[2]}`, kind: 'route', container: null, line: lineOf(text, m.index), signature: m[0].trim() });
    }
    return items;
}

function extractGo(text) {
    const items = [];
    text.split(/\r?\n/).forEach((line, index) => {
        const no = index + 1;
        let m;
        if ((m = /^func\s+(?:\([^)]*\)\s*)?([A-Za-z_]\w*)\s*\(/.exec(line))) {
            push(items, line, no, m[1], /^func\s+\(/.test(line) ? 'method' : 'function');
            return;
        }
        if ((m = /^type\s+([A-Za-z_]\w*)\s+(struct|interface)\b/.exec(line))) push(items, line, no, m[1], m[2]);
    });
    return items;
}

function extractRust(text) {
    const items = [];
    text.split(/\r?\n/).forEach((line, index) => {
        const no = index + 1;
        let m;
        if ((m = /^\s*(?:pub(?:\([^)]*\))?\s+)?(?:async\s+)?(?:unsafe\s+)?fn\s+([A-Za-z_]\w*)/.exec(line))) { push(items, line, no, m[1], 'function'); return; }
        if ((m = /^\s*(?:pub(?:\([^)]*\))?\s+)?(struct|enum|trait|type)\s+([A-Za-z_]\w*)/.exec(line))) push(items, line, no, m[2], m[1]);
    });
    return items;
}

function extractObjectOriented(text) {
    const items = [];
    text.split(/\r?\n/).forEach((line, index) => {
        const no = index + 1;
        let m;
        if ((m = /(?:^|\s)(?:class|interface|enum|struct|record|object)\s+([A-Za-z_]\w*)/.exec(line))) { push(items, line, no, m[1], 'class'); return; }
        if ((m = /^\s*(?:@\w+(?:\([^)]*\))?\s*)*(?:public|private|protected|internal|static|final|abstract|override|open|suspend|async|virtual|sealed|fun|func|\s)+[\w<>[\],.?\s]+\s+([A-Za-z_]\w*)\s*\(/.exec(line))) push(items, line, no, m[1], 'method');
    });
    for (const m of text.matchAll(/@(Get|Post|Put|Delete|Patch|Request)Mapping\(\s*(?:value\s*=\s*)?["']([^"']+)["']/g)) {
        items.push({ name: `${m[1].toUpperCase()} ${m[2]}`, kind: 'route', container: null, line: lineOf(text, m.index), signature: m[0].trim() });
    }
    return items;
}

function extractPhp(text) {
    const items = [];
    text.split(/\r?\n/).forEach((line, index) => {
        const no = index + 1;
        let m;
        if ((m = /class\s+([A-Za-z_]\w*)/.exec(line))) { push(items, line, no, m[1], 'class'); return; }
        if ((m = /function\s+([A-Za-z_]\w*)\s*\(/.exec(line))) push(items, line, no, m[1], 'function');
    });
    return items;
}

function lineOf(text, index) {
    return text.slice(0, index || 0).split(/\r?\n/).length;
}

function extract(lang, text, ui) {
    if (lang === 'vue') {
        const blocks = [...text.matchAll(/<script[^>]*>([\s\S]*?)<\/script>/g)].map((m) => m[1]);
        return extractJs(blocks.length ? blocks.join('\n') : text, true);
    }
    if (lang === 'python') return extractPython(text);
    if (lang === 'go') return extractGo(text);
    if (lang === 'rust') return extractRust(text);
    if (lang === 'php') return extractPhp(text);
    if (lang === 'javascript' || lang === 'typescript') return extractJs(text, ui);
    return extractObjectOriented(text);
}

function buildIndex(roots) {
    const list = roots && roots.length ? roots : ['.'];
    const files = [];
    for (const root of list) walk(path.resolve(ROOT, root), files);
    const symbols = new Map();
    for (const file of files) {
        const relative = path.relative(ROOT, file).replace(/\\/g, '/');
        let text;
        try { text = fs.readFileSync(file, 'utf8'); } catch { continue; }
        const ext = path.extname(file).toLowerCase();
        const lang = LANGS[ext];
        const ui = /\.(tsx|jsx|vue)$/.test(ext) || /return\s*\(?\s*<[A-Za-z][\w.]*[\s/>]/.test(text);
        for (const item of extract(lang, text, ui)) {
            const id = `${relative}#${item.name}@${item.line}`;
            if (!symbols.has(id)) symbols.set(id, { id, path: relative, lang, ...item });
        }
    }
    const payload = {
        meta: { generatedAt: new Date().toISOString(), roots: list, files: files.length, symbols: symbols.size },
        symbols: [...symbols.values()].sort((a, b) => a.path.localeCompare(b.path) || a.line - b.line),
    };
    fs.mkdirSync(path.dirname(STORE), { recursive: true });
    fs.writeFileSync(STORE, JSON.stringify(payload, null, 2));
    return payload.meta;
}

function load() {
    if (!fs.existsSync(STORE)) return { meta: { symbols: 0, generatedAt: null }, symbols: [] };
    try { return JSON.parse(fs.readFileSync(STORE, 'utf8')); } catch { return { meta: { symbols: 0, generatedAt: null }, symbols: [] }; }
}

function query({ query: text, kind, path: within, limit } = {}) {
    const index = load();
    const needle = (text || '').toLowerCase();
    const max = Number.isInteger(limit) && limit > 0 ? limit : 50;
    const matches = index.symbols.filter((symbol) =>
        (!needle || symbol.name.toLowerCase().includes(needle) || symbol.signature.toLowerCase().includes(needle))
        && (!kind || symbol.kind === kind)
        && (!within || symbol.path.includes(within)));
    return { meta: index.meta, total: matches.length, returned: Math.min(matches.length, max), symbols: matches.slice(0, max) };
}

const TOOLS = [
    {
        name: 'symbol_index',
        description: 'Rebuild the project symbol index from source files. Run after adding or moving code.',
        inputSchema: { type: 'object', properties: { roots: { type: 'array', items: { type: 'string' }, description: 'Directories relative to the repository root; defaults to the whole repository.' } }, additionalProperties: false },
    },
    {
        name: 'symbol_search',
        description: 'Search indexed functions, methods, classes, components, types and routes by name or signature.',
        inputSchema: { type: 'object', properties: { query: { type: 'string' }, kind: { type: 'string' }, path: { type: 'string' }, limit: { type: 'integer' } }, additionalProperties: false },
    },
    {
        name: 'symbol_get',
        description: 'Return one indexed symbol by its id.',
        inputSchema: { type: 'object', properties: { id: { type: 'string' } }, required: ['id'], additionalProperties: false },
    },
    {
        name: 'symbol_list',
        description: 'List indexed symbols, optionally filtered by kind or path.',
        inputSchema: { type: 'object', properties: { kind: { type: 'string' }, path: { type: 'string' }, limit: { type: 'integer' } }, additionalProperties: false },
    },
    {
        name: 'symbol_stats',
        description: 'Report index coverage: generated time, file count, symbol count, and counts by kind.',
        inputSchema: { type: 'object', properties: {}, additionalProperties: false },
    },
];

function callTool(name, args) {
    if (name === 'symbol_index') return buildIndex(args?.roots);
    if (name === 'symbol_search') return query(args);
    if (name === 'symbol_list') return query({ kind: args?.kind, path: args?.path, limit: args?.limit });
    if (name === 'symbol_get') {
        const hit = load().symbols.find((symbol) => symbol.id === args?.id);
        return hit || { error: `unknown symbol id: ${args?.id}` };
    }
    if (name === 'symbol_stats') {
        const index = load();
        const byKind = {};
        for (const symbol of index.symbols) byKind[symbol.kind] = (byKind[symbol.kind] || 0) + 1;
        return { meta: index.meta, byKind };
    }
    throw new Error(`unknown tool: ${name}`);
}

function reply(id, result) { return { jsonrpc: '2.0', id, result }; }
function fail(id, code, message) { return { jsonrpc: '2.0', id, error: { code, message } }; }

async function handle(message) {
    const { id, method, params } = message;
    if (method === 'initialize') {
        return reply(id, { protocolVersion: PROTOCOL, capabilities: { tools: {} }, serverInfo: { name: 'project-symbols', version: '1.0.0' } });
    }
    if (method === 'notifications/initialized' || method === 'notifications/cancelled') return null;
    if (method === 'ping') return reply(id, {});
    if (method === 'tools/list') return reply(id, { tools: TOOLS });
    if (method === 'tools/call') {
        try {
            const value = callTool(params?.name, params?.arguments || {});
            return reply(id, { content: [{ type: 'text', text: JSON.stringify(value, null, 2) }] });
        } catch (error) {
            return reply(id, { content: [{ type: 'text', text: `error: ${error.message}` }], isError: true });
        }
    }
    if (id !== undefined) return fail(id, -32601, `method not found: ${method}`);
    return null;
}

async function serve() {
    const rl = readline.createInterface({ input: process.stdin });
    for await (const line of rl) {
        if (!line.trim()) continue;
        let message;
        try { message = JSON.parse(line); } catch { continue; }
        const response = await handle(message);
        if (response) process.stdout.write(`${JSON.stringify(response)}\n`);
    }
}

function cli(argv) {
    const [command, ...rest] = argv;
    if (command === 'index') return console.log(JSON.stringify(buildIndex(rest), null, 2));
    if (command === 'search') return console.log(JSON.stringify(query({ query: rest[0], kind: rest[1], limit: 100 }), null, 2));
    if (command === 'stats') {
        const index = load();
        const byKind = {};
        for (const symbol of index.symbols) byKind[symbol.kind] = (byKind[symbol.kind] || 0) + 1;
        return console.log(JSON.stringify({ meta: index.meta, byKind }, null, 2));
    }
    console.error('usage: node scripts/mcp-symbols.mjs [index [root...] | search <query> [kind] | stats]');
    process.exitCode = 2;
}

if (process.argv.length > 2) cli(process.argv.slice(2));
else serve();
