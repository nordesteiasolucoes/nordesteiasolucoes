import { createHash, randomUUID } from 'node:crypto';

const hash = rows => createHash('sha256').update(JSON.stringify(rows)).digest('hex');

export class ReviewQueue {
  #drafts = new Map();

  propose(input) {
    if (!Array.isArray(input) || input.length === 0) throw new TypeError('Nonempty records required');
    const normalized = input.map((row, index) => ({
      index,
      reference: typeof row?.reference === 'string' ? row.reference.trim() : '',
      title: typeof row?.title === 'string' ? row.title.trim() : ''
    }));
    const counts = new Map();
    for (const row of normalized) counts.set(row.reference, (counts.get(row.reference) ?? 0) + 1);
    const rows = normalized.map(row => ({
      ...row,
      issues: [
        ...(!row.reference ? ['MISSING_REFERENCE'] : []),
        ...(!row.title ? ['MISSING_TITLE'] : []),
        ...(row.reference && counts.get(row.reference) > 1 ? ['DUPLICATE_REFERENCE'] : [])
      ]
    }));
    const draft = { id: randomUUID(), digest: hash(rows), rows };
    this.#drafts.set(draft.id, draft);
    return structuredClone(draft);
  }

  approve(id, { reviewer, digest } = {}) {
    const draft = this.#drafts.get(id);
    if (!draft) throw new Error('Unknown or consumed draft');
    if (typeof reviewer !== 'string' || !reviewer.trim()) throw new Error('Explicit reviewer required');
    if (digest !== draft.digest) throw new Error('Reviewed digest does not match');
    if (draft.rows.some(row => row.issues.length)) throw new Error('Resolve validation issues before approval');
    this.#drafts.delete(id);
    return { id, reviewer: reviewer.trim(), digest, records: structuredClone(draft.rows) };
  }

  discard(id) {
    return this.#drafts.delete(id);
  }
}
