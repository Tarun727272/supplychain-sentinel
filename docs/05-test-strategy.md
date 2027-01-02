# Test Strategy

## Test levels
1. Unit: domain invariants, calculations, duplicate normalization, tolerance comparison, state transitions.
2. Service/component: transactional use cases, repository behavior, audit event creation.
3. Integration: database migrations, JPA constraints, authentication and authorization.
4. API: validation, status codes, contracts, pagination, error format.
5. Security: unauthenticated access, role escalation, cross-supplier access, self-approval, mass assignment, sensitive-data leakage.
6. End-to-end: supplier onboarding → PO → invoice → exception review → approval/rejection → audit verification.

## Synthetic fixtures
Use deterministic synthetic suppliers, buyers, users, POs, invoices, and screening fixtures. Never use employer or customer data.

## Day 4 datasource checks
The Spring Boot context test activates the test profile, obtains a JDBC connection, verifies it is valid, and asserts that the database product is H2. This ensures routine Maven tests do not require Docker, a running MySQL server, or developer credentials. Compose syntax and actual MySQL readiness must additionally be checked with docker compose config --quiet and docker compose up -d mysql on a machine with Docker.

## Day 5 migration checks
The Flyway integration test runs the real versioned migration against the isolated H2 database in MySQL compatibility mode. It verifies that V1 is recorded and all three identity tables exist, then checks that duplicate usernames and orphaned user-role assignments are rejected by database constraints. CI executes these tests as part of Maven verify. A real MySQL migration smoke test remains part of the consolidated local verification.

## Day 6 identity domain checks
Focused JUnit tests cover required role fields, description bounds, username/email normalization, invalid identity values, immutable role collections, role assignment/removal, idempotent repeated operations, conflicting role IDs, and invalid timestamps. These tests exercise domain invariants without starting Spring or connecting to a database. They do not replace later API-level authorization tests.

## Quality gates
Build and unit tests pass on every PR. Integration tests run against MySQL/Testcontainers. Security-critical tests are not skipped without documented reason. Coverage is tracked as a trend and does not replace business-rule coverage.


## Day 7 credential security checks
BCrypt tests verify hashing, correct/incorrect password matching, empty/null input handling, minimum length, and the 72-byte maximum. Authentication tests verify username normalization, valid credentials, generic failure for unknown users and wrong passwords, disabled-account rejection, and missing-credential handling without a user lookup. These tests use synthetic identities and low BCrypt cost only in unit tests; application configuration uses cost 12. Timing equalization is best-effort and must be complemented by rate limiting, monitoring, and production load testing.
