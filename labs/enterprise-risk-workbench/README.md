# Enterprise Risk Workbench

[← Engineering labs](../README.md)

An independent full-stack lab for demonstrating **Java 21, Spring Boot, Angular, PostgreSQL, Flyway and server-side tenant isolation**. The domain uses fictional risk records only. It is not GRO source code and contains no commercial data.

## Architecture

```mermaid
flowchart LR
    UI[Angular UI] -->|JSON / local proxy| API[Spring Boot API]
    API --> AUTH[Spring Security identity]
    AUTH --> SCOPE[Tenant and role scope]
    SCOPE --> JDBC[Parameterized JDBC queries]
    JDBC --> PG[(PostgreSQL 16)]
    F[Flyway migration] --> PG
```

The authenticated identity determines both tenant and role. The client cannot choose a tenant for a database query. Every record query includes the tenant key. A composite primary key permits the same identifier in separate tenants.

| Account | Tenant | Permission |
| --- | --- | --- |
| alpha-editor | alpha | Read and create |
| alpha-viewer | alpha | Read only |
| beta-editor | beta | Read and create |

## Run locally

Requires JDK 21, Maven, Docker Compose, and Node.js 22.12+ (or 24).
Use a fresh terminal, locally generated **distinct** passwords (12+ characters), and an isolated database. Do not reuse a commercial database or password.

1. Set environment variables LAB_DB_PASSWORD, LAB_ALPHA_EDITOR_PASSWORD, LAB_ALPHA_VIEWER_PASSWORD and LAB_BETA_EDITOR_PASSWORD in the shell. See the account table above for usernames. On PowerShell, for example, set each via `$env:LAB_DB_PASSWORD = "<your local lab password>"`. Do not write real credentials into tracked files.
2. From this directory: `docker compose up -d` and wait for the database to be healthy.
3. In backend/: `mvn test` followed by `mvn spring-boot:run`.
4. In frontend/: `npm install`, `npm test`, `npm run build`, then `npm start`.
5. Open http://127.0.0.1:4200 and connect with a synthetic account. The Angular development proxy routes requests to the loopback API.

The included seed uses deliberately identical UUIDs in separate tenants. Compare an alpha login with a beta login; the viewer cannot create records. Only synthetic entries should be entered.

## Quality checks

- Backend: eight Spring Boot integration tests exercise authentication, cross-tenant access, viewer restrictions, creation, tenant injection and validation against PostgreSQL.
- Frontend: six executable Node tests cover counts and combined risk filtering; Angular production build is part of the CI workflow.
- [Continuous integration](https://github.com/nordesteiasolucoes/nordesteiasolucoes/actions) runs backend tests against a dedicated PostgreSQL service, frontend tests and build. [Initial CI run: passed](https://github.com/nordesteiasolucoes/nordesteiasolucoes/actions/runs/52635422382). Eight backend integration tests and six frontend logic tests passed, as did the Angular production build.

## Security boundaries and limitations

The lab serves on localhost, uses configurable synthetic users and stateless HTTP Basic, and accepts JSON for writes. This is explicitly not intended for public deployment. Real deployments need TLS, OAuth/OIDC or another production authentication design, appropriate CSRF and CORS controls, database-level isolation, secrets management, auditing, availability controls, and a fuller threat model. No persistence is claimed beyond PostgreSQL; the Angular page is a local demonstration, not a hosted production service. Dependencies are pinned at the top level; npm transitive resolution is not locked in this initial lab.

Assistant-assisted, independently written educational implementation; not a claim of personal authorship of every line or an independent security certification.

[Professional profile](../../README.md)
