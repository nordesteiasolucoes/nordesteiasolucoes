import test from 'node:test';
import assert from 'node:assert/strict';
import { ReviewQueue } from './engine.mjs';
const input = [{ reference: ' A-1 ', title: ' Example ' }];
const setup = () => { const q = new ReviewQueue(); return { q, d: q.propose(input) }; };
test('normalizes structured fields', () => {
  const { d } = setup(); assert.equal(d.rows[0].reference, 'A-1'); assert.equal(d.rows[0].title, 'Example');
});
test('blocks empty input', () => assert.throws(() => new ReviewQueue().propose([]), /Nonempty/));
test('blocks missing fields', () => {
  const q = new ReviewQueue(); const d = q.propose([{}]);
  assert.throws(() => q.approve(d.id, { reviewer: 'R', digest: d.digest }), /validation/);
});
test('flags every duplicated reference', () => {
  const q = new ReviewQueue(); const d = q.propose([input[0], { reference: 'A-1', title: 'duplicate' }]);
  assert.ok(d.rows.every(row => row.issues.includes('DUPLICATE_REFERENCE')));
});
test('requires explicit reviewer', () => {
  const { q, d } = setup(); assert.throws(() => q.approve(d.id, { digest: d.digest }), /reviewer/);
});
test('rejects wrong digest', () => {
  const { q, d } = setup(); assert.throws(() => q.approve(d.id, { reviewer: 'R', digest: 'wrong' }), /digest/);
});
test('changed client copy cannot alter authoritative records', () => {
  const { q, d } = setup(); d.rows[0].title = 'Tampered';
  const result = q.approve(d.id, { reviewer: 'R', digest: d.digest });
  assert.equal(result.records[0].title, 'Example');
});
test('approval cannot be replayed', () => {
  const { q, d } = setup(); const approval = { reviewer: 'R', digest: d.digest };
  assert.equal(q.approve(d.id, approval).records.length, 1);
  assert.throws(() => q.approve(d.id, approval), /consumed/);
});
test('discarded draft cannot be approved', () => {
  const { q, d } = setup(); assert.equal(q.discard(d.id), true);
  assert.throws(() => q.approve(d.id, { reviewer: 'R', digest: d.digest }), /consumed/);
});
