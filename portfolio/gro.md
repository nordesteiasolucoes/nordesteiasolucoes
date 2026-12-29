[← Portfolio index](README.md) · [Professional profile](../README.md)

# GRO — Occupational Risk Management SaaS

**Enterprise software · B2B SaaS · Occupational health and safety**

## Problem
Organizations need a consistent way to manage occupational risks, associated evidence, action plans and regulatory workflows across companies and teams.

## My engineering contribution
Full-stack development, domain modeling, API design, access control, database migrations, testing and deployment workflows.

## Technical approach
- Java 21 and Spring Boot for domain services and REST APIs.
- Angular and TypeScript for role-specific business interfaces.
- PostgreSQL and Flyway for relational data and versioned migrations.
- Multi-tenant architecture, role-based authorization and tenant data isolation.
- Docker and Redis in the application infrastructure.
- Integration work for Brazilian eSocial occupational safety workflows.

## Architecture — conceptual view
```mermaid
flowchart LR
    U[Authorized users] --> F[Angular application]
    F --> B[Spring Boot API]
    B --> A[Authorization and tenant context]
    A --> D[(PostgreSQL)]
    B --> R[(Redis)]
    B --> E[External integration boundary]
```

## Engineering decisions
Tenant isolation and permissions are treated as security boundaries, not just UI filters. Database changes are versioned, and integration work is validated separately from the production environment.

## Project status and evidence
Commercial software under ongoing development and validation. This case study reflects the architecture and engineering work, not a claim that every planned module is complete. Implementation details, customer data, credentials and production configuration are intentionally private.

---

**Portfolio scope:** a high-level professional case study; diagrams are conceptual, not production infrastructure maps.

[Contact Jader Jackson on LinkedIn](https://www.linkedin.com/in/jader-jackson/)
