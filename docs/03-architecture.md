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
Java 21, Spring Boot 3.4.1, Spring Web, Validation, JDBC, MySQL 8.4, H2 for isolated tests, Security, Spring Data JPA, Flyway, Maven, JUnit 5, Mockito, Testcontainers, OpenAPI, Docker Compose, GitHub Actions.

## Request flow
HTTP request → authentication/authorization → DTO validation → transactional application service → domain invariants → persistence and audit event → response DTO.

## Persistence and local infrastructure
The local MySQL 8.4 service is defined in compose.yaml and persists data in the named mysql_data volume. Its host port is bound to loopback only. The application datasource reads host, port, database, username, and password from environment variables; the local profile uses the non-root sentinel_app account. The test profile uses an in-memory H2 database and does not require Docker or developer credentials. Flyway schema ownership and migrations are Day 5 scope.

## Cross-cutting API error contract
Handled errors use a stable response containing timestamp, HTTP status, machine-readable code, safe message, and request path. Bean-validation failures map to HTTP 400 / VALIDATION_ERROR; status exceptions retain their HTTP status; unexpected exceptions map to HTTP 500 / INTERNAL_ERROR. Internal exception messages and stack traces are not returned to clients.

## Runtime profiles
- local is the default developer profile and uses application-level INFO logging and the local MySQL datasource.
- test uses an ephemeral server port, an isolated in-memory H2 datasource, restricted actuator exposure, and WARN-level root logging.
- Secrets and environment-specific infrastructure values must be injected externally, never committed.

## Design constraints
Controllers contain no business rules. DTOs are separate from JPA entities. Authorization is server-side. A request-supplied tenant or supplier identifier is never proof of ownership. Money uses BigDecimal and explicit currency. State transitions are explicit. Audit data excludes passwords and tokens. Database migrations are the schema source of truth.

## Security limitations at this milestone
The global handler sanitizes error responses; it does not provide authentication, authorization, tenant isolation, rate limiting, or audit recording. The local MySQL setup is for development only and does not establish production-grade TLS, backup, monitoring, or access controls. Those controls remain later work. No real customer data, payment rails, bank connectivity, or sanctions services are used.
