# Tenant isolation in Java 21

[← Engineering labs](../README.md)

A small, original portfolio demonstration of application-level tenant isolation, write permissions and tenant-scoped audit records. Uses synthetic records only.

## Run

Requires JDK 21. From this directory:

```bash
java TenantIsolationLab.java
```

The executable checks cover tenant-scoped reads and lists, guessed identifiers, repeated identifiers across tenants, role restrictions, validation and audit boundaries. Any failed check exits with an error.

## Design

The storage key combines the authenticated tenant with the record ID. The service derives access scope from an identity object rather than a supplied target tenant. Read and write permissions are explicitly separated.

## Boundaries

This is an in-memory design exercise, not a Spring Boot service or production security implementation. Identities are simulated, not authenticated. It does not implement concurrency guarantees, a database, RLS, OAuth or a tamper-resistant audit trail. In production, identities must come from trusted authentication, with additional authorization and persistence controls.

This assistant-assisted demonstration was created independently for the professional portfolio. It contains no GRO implementation or customer data.
