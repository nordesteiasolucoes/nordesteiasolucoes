# Document review workflow — Node.js

[← Engineering labs](../README.md)

An independent demonstration of structured data validation, duplicate detection, explicit human review, submission integrity and single-use approval.

## Run

Requires Node.js 22 or newer. From this directory:

```bash
node --test engine.test.mjs
```

## Design

The review queue keeps the authoritative normalized draft in memory and returns a detached copy. The approval must reference the correct digest and an explicit reviewer; invalid or consumed drafts cannot be approved. A client-side modification does not change the authoritative records.

## Boundaries

The digest identifies the proposed version; it is not authentication, a digital signature or proof that a human actually read the data. Reviewer identity is simulated. This example does not implement AI inference, OCR, file parsing, persistent storage, authorization or production ingestion.

This assistant-assisted demonstration uses synthetic structured data and contains no commercial implementation.
