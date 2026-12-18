/**
 * Commit identity gate: the author and committer must be a human account; an agent or bot identity never commits.
 * - No argument: check GIT_AUTHOR_IDENT and GIT_COMMITTER_IDENT (environment overrides included) and require them to
 *   equal this clone's configured user.name and user.email, so an agent cannot stand in with GIT_AUTHOR_NAME;
 * - `--audit`: check the author and committer of every commit on refs/heads;
 * - `--range <rev-range>`: check the author and committer of every non-merge commit in the range.
 * No person is hardcoded: the human account is whatever the clone configures, and agent shape is recognised by
 * name and email form (*-agent, agent@local, [bot], copilot, ...).
 * Rule: .agents/rules/workflow/identity/rule.md
 * Usage: node scripts/check-commit-identity.mjs [--audit | --range <rev-range>]
 */
import { execFileSync } from 'node:child_process';

const BOT_NAME = /(^|[-_.\s])(agent|bot|copilot|automation|assistant)([-_.\s]|$)|\bbot\b|\[bot\]$/i;
const BOT_EMAIL = /@(local|localhost|localdomain)$|(^|[-_+.])(agent|bot|copilot|automation)([-_+.]|@)/i;
const prefix = '[check-commit-identity]';
const problems = [];

function fail(message) {
    console.error(`${prefix} ${message}`);
    process.exit(1);
}

const args = process.argv.slice(2);
let audit = false;
let range = null;
for (let index = 0; index < args.length; index += 1) {
    const arg = args[index];
    if (arg === '--audit') { audit = true; continue; }
    if (arg === '--range') {
        range = args[index + 1] ?? '';
        index += 1;
        if (!range) fail('--range needs a git revision range');
        continue;
    }
    fail(`unknown argument ${arg}; usage: node scripts/check-commit-identity.mjs [--audit | --range <rev-range>]`);
}
if (audit && range) fail('--audit and --range cannot be combined');

/** Run one git command and return its trimmed stdout. */
function git(argv) {
    return execFileSync('git', argv, { encoding: 'utf8' }).trim();
}

/** Read one git configuration value; an unset key returns an empty string. */
function configValue(key) {
    try {
        return git(['config', '--get', key]);
    } catch {
        return '';
    }
}

/** `Name <email> 1700000000 +0800` -> { name, email }. */
function parseIdent(text) {
    const match = /^(.*?)<([^>]*)>/.exec(text);
    return match
        ? { name: match[1].trim(), email: match[2].trim() }
        : { name: String(text).trim(), email: '' };
}

/** Reasons a name or email looks like an agent or bot; a human account returns an empty list. */
function botReasons(identity) {
    const reasons = [];
    if (BOT_NAME.test(identity.name)) reasons.push(`name '${identity.name}' looks like an agent or bot`);
    if (BOT_EMAIL.test(identity.email)) reasons.push(`email '${identity.email}' is not a human account`);
    return reasons;
}

/** Check `sha\x1fan\x1fae\x1fcn\x1fce` rows and report every finding before exiting. */
function report(rows, label) {
    let bad = 0;
    for (const row of rows) {
        const [sha, an, ae, cn, ce] = row.split('\u001f');
        const author = botReasons({ name: an, email: ae });
        const committer = botReasons({ name: cn, email: ce });
        if (!author.length && !committer.length) continue;
        bad += 1;
        for (const reason of [...author, ...committer]) problems.push(`${sha.slice(0, 7)} ${reason}`);
    }
    if (bad) {
        console.error(`${prefix} ${label}: agent or bot identities found:`);
        for (const problem of problems) console.error(`${prefix} ${problem}`);
        process.exit(1);
    }
    console.log(`${prefix} ${rows.length} commit(s) in ${label} carry human author and committer identities.`);
    process.exit(0);
}

if (audit) {
    const branches = git(['for-each-ref', '--format=%(refname)', 'refs/heads']);
    const rows = branches
        ? git(['log', '--branches', '--format=%H%x1f%an%x1f%ae%x1f%cn%x1f%ce']).split(/\r?\n/).filter(Boolean)
        : [];
    report(rows, 'refs/heads');
}

if (range) {
    if (/^0{40}\.\.(.+)$/.test(range)) range = range.slice(42);
    let rows;
    try {
        rows = git(['log', '--no-merges', '--format=%H%x1f%an%x1f%ae%x1f%cn%x1f%ce', range]).split(/\r?\n/).filter(Boolean);
    } catch {
        fail(`cannot read commits in range ${range}`);
    }
    report(rows, `range ${range}`);
}

const humanName = configValue('user.name');
const humanEmail = configValue('user.email');
if (!humanName || !humanEmail) {
    problems.push('this clone has no human account: run git config user.name and git config user.email first');
}

const author = parseIdent(git(['var', 'GIT_AUTHOR_IDENT']));
const committer = parseIdent(git(['var', 'GIT_COMMITTER_IDENT']));

for (const [role, identity] of [['author', author], ['committer', committer]]) {
    for (const reason of botReasons(identity)) problems.push(`${role}: ${reason}`);
    if (humanName && humanEmail && (identity.name !== humanName || identity.email !== humanEmail)) {
        problems.push(
            `${role} '${identity.name} <${identity.email}>' is not this clone's configured human account '${humanName} <${humanEmail}>'`
        );
    }
}

if (problems.length) {
    console.error(`${prefix} this commit carries a non-human identity:`);
    for (const problem of problems) console.error(`${prefix} ${problem}`);
    console.error(`${prefix} fix: set user.name and user.email to your own account,`);
    console.error(`${prefix} and unset GIT_AUTHOR_NAME / GIT_AUTHOR_EMAIL / GIT_COMMITTER_NAME / GIT_COMMITTER_EMAIL.`);
    process.exit(1);
}

console.log(`${prefix} author and committer are both ${author.name} <${author.email}>.`);
