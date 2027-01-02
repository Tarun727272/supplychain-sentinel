# Architecture and Technical Design

## Style
A modular monolith with clear domain boundaries. This keeps the MVP deployable and testable without premature microservices.

## Modules
- identity: users, roles, authentication, authorization.
- supplier: supplier profile and lifecycle.
- procurement: purchase orders and lines.
- invoicing: submission, validation, duplicate checks.
- approvals: reviewer/approver workflow and segregation of duties.
- compliance: synthetic screening alerts and dispositions.
- audit: append-only domain/security events.
- reporting: exception and workflow summaries.
- platform.api.error: shared REST error contract and exception translation.
- platform.health: operational health endpoint.
- platform.config: cross-cutting runtime and persistence configuration.

## Technology baseline
Java 21, Spring Boot 3.4.1, Spring Web, Validation, JDBC, MySQL 8.4, H2 for isolated tests, Flyway, Security, Spring Data JPA, Maven, JUnit 5, Mockito, Testcontainers, OpenAPI, Docker Compose, GitHub Actions.

## Request flow
HTTP request → authentication/authorization → DTO validation → transactional application service → domain invariants → persistence and audit event → response DTO.

## Persistence and schema lifecycle
Flyway is the schema source of truth. Versioned SQL migrations live under `src/main/resources/db/migration` and are applied automatically at application startup. V1 creates the identity persistence foundation:
- `app_user`: stable UUID key, unique username/email, password-hash storage, enabled flag, timestamps.
- `app_role`: unique role code and description.
- `user_role`: composite key and foreign keys for user-role assignment.

The database enforces uniqueness and referential integrity. Role assignment is not exposed as an API in this milestone. Password hashes are stored as opaque values; password hashing/authentication arrive in later identity milestones. No default users or privileged roles are seeded by the migration.

## Identity domain model (Day 6)
The `identity.domain` package contains immutable `User` and `Role` records and a `RoleCode` enum. The model normalizes usernames and email addresses, validates required fields and bounds, and defensively copies assigned roles. Role assignment/removal returns a new user aggregate, rejects conflicting role identifiers and invalid timestamps, and is idempotent for repeated assignments/removal. The role catalogue represents platform administration, buyer operations, finance review/approval, compliance analysis, audit read access, and supplier access.

These are domain invariants, not a security boundary. No endpoint or service may trust a client-supplied role list; authorization must be derived from authenticated server-side identity and enforced in later milestones. Password hashes are opaque domain values; Day 6 does not implement password hashing or authentication.

## Local infrastructure
The local MySQL 8.4 service is defined in compose.yaml and persists data in the named mysql_data volume. Its host port is bound to loopback only. The application datasource reads host, port, database, username, and password from environment variables; the local profile uses the non-root sentinel_app account. The test profile uses an in-memory H2 database and does not require Docker or developer credentials.

## Cross-cutting API error contract
Handled errors use a stable response containing timestamp, HTTP status, machine-readable code, safe message, and request path. Bean-validation failures map to HTTP 400 / VALIDATION_ERROR; status exceptions retain their HTTP status; unexpected exceptions map to HTTP 500 / INTERNAL_ERROR. Internal exception messages and stack traces are not returned to clients.

## Runtime profiles
- local is the default developer profile and uses application-level INFO logging and the local MySQL datasource.
- test uses an ephemeral server port, an isolated in-memory H2 datasource, restricted actuator exposure, and WARN-level root logging.
- Secrets and environment-specific infrastructure values must be injected externally, never committed.

## Design constraints
Controllers contain no business rules. DTOs are separate from JPA entities. Authorization is server-side. A request-supplied tenant or supplier identifier is never proof of ownership. Money uses BigDecimal and explicit currency. State transitions are explicit. Audit data excludes passwords and tokens. Database migrations are the schema source of truth.

## Security limitations at this milestone
The migration establishes persistence constraints, not authentication or authorization. Password hashing, role administration, tenant ownership checks, audit recording, production TLS, backup, monitoring, and secret management remain later work. No real customer data, payment rails, bank connectivity, or sanctions services are used.


## Credential security foundation (Day 7)
The identity application layer defines a read-only `UserLookupPort` and a `CredentialAuthenticationService`. Passwords are hashed with BCrypt cost 12 through Spring Security Crypto; raw passwords are not persisted. The password credential service enforces a 12–72 UTF-8-byte input boundary compatible with BCrypt's 72-byte limit. Authentication normalizes usernames, performs a dummy BCrypt comparison for missing/invalid accounts to reduce account-enumeration timing differences, rejects disabled users, and returns no authenticated user for all credential failures. The service returns the same generic message for invalid credentials.

This is an application-layer foundation only. No HTTP login/registration endpoint, persistence adapter, session/JWT issuance, rate limiter, lockout policy, MFA, or route authorization is included. A real adapter must load only server-side persisted password hashes; request payloads must never supply roles or password hashes. JWT validation and server-side authorization are Day 8.
