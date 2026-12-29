[← Portfolio index](README.md) · [Professional profile](../README.md)

# SAPsi — Psychological Care Management Software

**Digital healthcare · Institutional workflows · Privacy-aware application design**

## Problem
Psychological care teams need a structured environment for managing clinical workflows, user access and documentation.

## My engineering contribution
Full-stack development, user workflows, authentication, testing, deployment preparation and administrative features.

## Technical approach
- JavaScript, HTML, CSS and Vite for the web application.
- Supabase and PostgreSQL for backend services and persistence.
- Authentication and access-control workflows.
- Audio recording, transcription and document-processing functionality.
- Regression testing and controlled release preparation.

## Architecture — conceptual view
```mermaid
flowchart LR
    U[Authorized professionals] --> W[Web application]
    W --> A[Authentication and access control]
    A --> S[Backend services]
    S --> D[(PostgreSQL)]
    W --> P[Document and audio processing]
```

## Engineering decisions
Clinical information must not be used as portfolio material. Public documentation focuses on architecture and quality engineering, while application code and sensitive data remain private.

## Project status and evidence
The public engineering case study documents a previously audited homologation baseline, including its reported test results and limitations. These historical results do not constitute a current independent security certification.

**Evidence:** [SAPsi public engineering repository](https://github.com/nordesteiasolucoes/sapsi-portfolio).

---

**Portfolio scope:** a high-level professional case study; diagrams are conceptual, not production infrastructure maps.

[Contact Jader Jackson on LinkedIn](https://www.linkedin.com/in/jader-jackson/)
