[← Portfolio index](README.md) · [Professional profile](../README.md)

# SIGEL / SELICE — Supervised Teaching Internship Management

**Education technology · Public-sector information systems · Workflow digitization**

## Problem
Supervised teaching internships involve students, schools, universities and education professionals. Coordinated registration, tracking and validation workflows are needed across institutions.

## My engineering contribution
Conception, requirements analysis, business rules, workflow design, prototyping and initial software development as a systems analyst and developer. The project was subsequently handed to the institutional technical team for adaptation and integration.

## Technical approach
- Spring Boot backend and REST API development in SELICE.
- PostgreSQL-based persistence and structured business rules.
- Role-aware authentication and authorization.
- Web workflows for registration, monitoring, reports and validation.
- Institutional integration and technical handover.

## Architecture — conceptual view
```mermaid
flowchart LR
    P[Students and education professionals] --> W[Web workflows]
    I[Institutional coordinators] --> W
    W --> A[Application API]
    A --> B[Business rules and authorization]
    B --> D[(Institutional data)]
```

## Engineering decisions
Map institutional responsibilities and approval flows before implementing the technical workflows. Support handover to the responsible institutional team rather than treating the system as a personal commercial product.

## Project status and evidence
Institutional project, also referred to previously as SELICE. My initial design and development contribution is distinct from later work by the institution. Current production availability is not asserted. No government source code, internal endpoints or student data are published.

---

**Portfolio scope:** a high-level professional case study; diagrams are conceptual, not production infrastructure maps.

[Contact Jader Jackson on LinkedIn](https://www.linkedin.com/in/jader-jackson/)
