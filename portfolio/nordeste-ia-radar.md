[← Portfolio index](README.md) · [Professional profile](../README.md)

# Nordeste IA Radar — Public Procurement Intelligence

**GovTech SaaS · Data engineering · Decision support**

## Problem
Public procurement information is distributed across multiple sources. A structured data pipeline can help users discover opportunities and evaluate procurement-related signals.

## My engineering contribution
Backend and full-stack development, data ingestion, structured persistence, scoring logic and dashboard workflows.

## Technical approach
- Java 21, Spring Boot and Gradle.
- Angular for data-oriented dashboards.
- PostgreSQL and Flyway.
- REST APIs, authentication and Docker.
- Integration work with public procurement data sources, including PNCP and Ceará procurement sources.
- Risk and opportunity scoring designed as decision support, not a determination of wrongdoing.

## Architecture — conceptual view
```mermaid
flowchart LR
    S[Public procurement sources] --> I[Ingestion and parsing]
    I --> N[Normalization and validation]
    N --> D[(Structured data)]
    D --> R[Scoring and filters]
    R --> A[API]
    A --> U[Dashboard]
```

## Engineering decisions
Separate source ingestion from analytical processing so that source-specific parsing and data quality can be handled independently. Scoring should be interpretable and traceable to the underlying data.

## Project status and evidence
The project has undergone MVP and data-pipeline validation work. Commercial readiness and current availability are not asserted here; the underlying implementation is private.

---

**Portfolio scope:** a high-level professional case study; diagrams are conceptual, not production infrastructure maps.

[Contact Jader Jackson on LinkedIn](https://www.linkedin.com/in/jader-jackson/)
