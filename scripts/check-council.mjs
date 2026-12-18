/**
 * Validate council records and vote arithmetic under .agents/rules/workflow/council/rule.md.
 * Usage: node scripts/check-council.mjs [--self-test]
 * Evidence authenticity and execution permission require review, not this structural check.
 */
import fs from 'node:fs';
import path from 'node:path';
import assert from 'node:assert/strict';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const text = (value) => typeof value === 'string' && value.trim().length > 0;
const object = (value) => value !== null && typeof value === 'object' && !Array.isArray(value);

function validate(record) {
    const errors = [];
    const require = (condition, message) => { if (!condition) errors.push(message); };
    if (!object(record)) return ['record must be an object'];
    require(/^D-\d+$/.test(record.id), 'invalid decision id');
    require(/^T-\d+$/.test(record.task), 'invalid task id');
    require(['proposed', 'voting', 'decided', 'blocked', 'superseded'].includes(record.status), 'invalid status');
    for (const field of ['subject', 'mandate', 'chair', 'reviewTrigger']) {
        require(text(record[field]), `${field} is required`);
    }
    require(Number.isInteger(record.revision) && record.revision > 0, 'revision must be positive');
    require(record.supersedes === null || (/^D-\d+$/.test(record.supersedes) && record.supersedes !== record.id),
        'supersedes must name an earlier decision or be null');
    for (const field of ['electorate', 'excludedSeats', 'constraints', 'options', 'ballots', 'alternatives']) {
        require(Array.isArray(record[field]) && record[field].every(object), `${field} must contain objects`);
    }
    if (record.suggestions !== undefined) {
        const validSuggestions = Array.isArray(record.suggestions) && record.suggestions.every((suggestion) =>
            object(suggestion) && ['author', 'text', 'evidence', 'response'].every((field) => text(suggestion[field])));
        require(validSuggestions, 'suggestions must have author, text, evidence, and response');
    }
    if (errors.length) return errors;
    const participants = new Set();
    for (const member of record.electorate) {
        require(text(member.participant) && !participants.has(member.participant), 'duplicate or missing participant');
        participants.add(member.participant);
        require(['human', 'agent'].includes(member.kind), 'invalid participant kind');
        require(Array.isArray(member.seats) && member.seats.length > 0 && member.seats.every(text), 'member needs seats');
        require(text(member.evidence), 'member needs evidence source');
    }
    for (const exclusion of record.excludedSeats) {
        require(text(exclusion.seat) && text(exclusion.reason), 'excluded seat needs reason');
    }
    const constraints = new Set();
    for (const constraint of record.constraints) {
        require(text(constraint.id) && !constraints.has(constraint.id), 'duplicate or missing constraint');
        constraints.add(constraint.id);
        require(text(constraint.requirement) && text(constraint.evidence), 'constraint needs requirement and evidence');
    }
    const options = new Map();
    for (const option of record.options) {
        require(text(option.id) && option.id !== 'abstain' && !options.has(option.id), 'duplicate or invalid option');
        options.set(option.id, option);
        for (const field of ['route', 'benefits', 'costs', 'risks', 'constraintEvidence', 'validation']) {
            require(text(option[field]), `option ${option.id} needs ${field}`);
        }
        require(typeof option.eligible === 'boolean', 'option eligibility must be boolean');
    }
    const voters = new Set();
    const support = new Map();
    for (const ballot of record.ballots) {
        require(participants.has(ballot.participant) && !voters.has(ballot.participant), 'unknown or duplicate voter');
        voters.add(ballot.participant);
        require(ballot.revision === record.revision, 'stale ballot revision');
        require(ballot.choice === 'abstain' || options.has(ballot.choice), 'unknown ballot option');
        for (const field of ['evidence', 'risks', 'objections']) require(text(ballot[field]), `ballot needs ${field}`);
        require(['high', 'medium', 'low'].includes(ballot.confidence), 'invalid confidence');
        if (ballot.choice !== 'abstain') support.set(ballot.choice, (support.get(ballot.choice) || 0) + 1);
    }
    if (['voting', 'decided'].includes(record.status)) {
        require(participants.size >= 3, 'at least three actual participants required');
        require(options.size >= 2, 'at least two options required');
    } else if (record.status === 'proposed') {
        require(record.ballots.length === 0, 'proposed record cannot contain votes');
    }
    if (record.status === 'decided') {
        const selected = options.get(record.selected);
        require(Boolean(selected?.eligible), 'selected option must be eligible');
        require(voters.size >= Math.ceil(participants.size * 2 / 3), 'quorum not met');
        require((support.get(record.selected) || 0) > participants.size / 2, 'strict electorate majority not met');
        const alternatives = new Set();
        for (const alternative of record.alternatives) {
            require(options.has(alternative.option) && alternative.option !== record.selected
                && !alternatives.has(alternative.option), 'invalid or duplicate alternative');
            alternatives.add(alternative.option);
            require(['deferred', 'rejected'].includes(alternative.disposition), 'invalid alternative disposition');
            require(text(alternative.reason) && text(alternative.revisit), 'alternative needs reason and revisit condition');
        }
        require(alternatives.size === options.size - 1, 'every non-selected route needs disposition');
    } else if (record.status !== 'superseded') {
        require(record.selected === null, 'only a decided record can select a route');
    }
    require(object(record.execution), 'execution permission record required');
    if (object(record.execution)) {
        require(typeof record.execution.authorized === 'boolean', 'execution.authorized must be boolean');
        require(Array.isArray(record.execution.pending) && record.execution.pending.every(text), 'invalid pending permissions');
        if (record.execution.authorized) {
            require(text(record.execution.evidence), 'execution authorization needs separate evidence');
            require(record.execution.pending?.length === 0, 'authorized execution cannot have pending permissions');
        }
    }
    return errors;
}

function selfTest() {
    const member = (participant) => ({ participant, kind: 'agent', seats: ['verification'], evidence: 'fixture' });
    const option = (id) => ({ id, route: id, benefits: 'test', costs: 'test', risks: 'test',
        eligible: true, constraintEvidence: 'fixture', validation: 'fixture' });
    const ballot = (participant, choice) => ({ participant, choice, revision: 1,
        evidence: 'fixture', confidence: 'medium', risks: 'fixture', objections: 'fixture' });
    const valid = {
        id: 'D-001', task: 'T-636', status: 'decided', subject: 'Fixture only', mandate: 'No execution',
        supersedes: null, revision: 1, chair: 'p1', reviewTrigger: 'New evidence',
        electorate: ['p1', 'p2', 'p3'].map(member), excludedSeats: [], constraints: [],
        options: ['A', 'B'].map(option), ballots: [ballot('p1', 'A'), ballot('p2', 'A')],
        selected: 'A', alternatives: [{ option: 'B', disposition: 'deferred', reason: 'fixture', revisit: 'new evidence' }],
        execution: { authorized: false, evidence: '', pending: ['data deletion consent'] },
    };
    assert.deepEqual(validate(valid), []);
    const check = (change, error) => {
        const record = structuredClone(valid);
        change(record);
        assert.ok(validate(record).some((message) => message.includes(error)), error);
    };
    check((r) => { r.ballots = [r.ballots[0]]; }, 'quorum');
    check((r) => { r.ballots[1].choice = 'B'; }, 'majority');
    check((r) => { r.ballots[1].choice = 'abstain'; }, 'majority');
    const withSuggestion = structuredClone(valid);
    withSuggestion.suggestions = [{ author: 'outside-seat', text: 'suggest A', evidence: 'fixture', response: 'pending review' }];
    assert.deepEqual(validate(withSuggestion), []);
    withSuggestion.ballots.pop();
    assert.ok(validate(withSuggestion).some((message) => message.includes('majority')));
    check((r) => { r.suggestions = [{ author: 'p1', text: 'no source' }]; }, 'suggestions must');
    check((r) => { r.ballots[1].participant = 'p1'; }, 'duplicate voter');
    check((r) => { r.ballots[1].participant = 'invented'; }, 'unknown');
    check((r) => { r.ballots[1].revision = 2; }, 'stale');
    check((r) => { r.options[0].eligible = false; }, 'eligible');
    check((r) => { r.selected = ['A', 'B']; }, 'eligible');
    check((r) => { r.execution.authorized = true; }, 'separate evidence');
    check((r) => { r.alternatives = []; }, 'non-selected');
    check((r) => { r.electorate = [r.electorate[0]]; }, 'three actual');
    check((r) => { r.status = 'blocked'; }, 'only a decided');
    check((r) => { r.status = 'proposed'; r.selected = null; }, 'cannot contain votes');
    const blocked = structuredClone(valid);
    blocked.status = 'blocked'; blocked.selected = null; blocked.ballots = [];
    assert.deepEqual(validate(blocked), []);
    blocked.electorate = [blocked.electorate[0]];
    assert.deepEqual(validate(blocked), []);
    blocked.status = 'voting';
    assert.ok(validate(blocked).some((message) => message.includes('three actual')));
    const tied = structuredClone(valid);
    tied.electorate.push(member('p4'));
    tied.ballots = [ballot('p1', 'A'), ballot('p2', 'A'), ballot('p3', 'B'), ballot('p4', 'B')];
    assert.ok(validate(tied).some((message) => message.includes('majority')));
    console.log('[check-council] self-test passed (majority, quorum, identity, consent, and blocked states)');
}

function main() {
    if (process.argv.slice(2).some((arg) => arg !== '--self-test')) throw new Error('unknown argument');
    if (process.argv.includes('--self-test')) return selfTest();
    const directory = path.join(root, '.agents', 'council', 'records');
    const index = fs.readFileSync(path.join(directory, 'records.md'), 'utf8');
    const queue = fs.readFileSync(path.join(root, '.agents', 'queue', 'task.md'), 'utf8');
    const records = new Map();
    const errors = [];
    for (const file of fs.readdirSync(directory).filter((name) => name.endsWith('.json'))) {
        let record;
        try { record = JSON.parse(fs.readFileSync(path.join(directory, file), 'utf8')); }
        catch (error) { errors.push(`${file}: ${error.message}`); continue; }
        for (const error of validate(record)) errors.push(`${file}: ${error}`);
        if (!object(record)) continue;
        if (records.has(record.id)) errors.push(`${file}: duplicate decision id`);
        records.set(record.id, record);
        if (!index.includes(`](${file})`)) errors.push(`${file}: missing index entry`);
        if (!queue.includes(`| ${record.task} |`)) errors.push(`${file}: task not found`);
    }
    for (const record of records.values()) {
        if (record.supersedes && !records.has(record.supersedes)) errors.push(`${record.id}: missing superseded record`);
    }
    if (errors.length) {
        errors.forEach((error) => console.error(`[check-council] ${error}`));
        process.exitCode = 1;
    } else console.log(`[check-council] passed (${records.size} records; evidence authenticity requires review)`);
}

try { main(); }
catch (error) {
    console.error(`[check-council] ${error.message}`);
    process.exitCode = 1;
}
