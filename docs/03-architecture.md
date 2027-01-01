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

## Technology baseline
Java 21, Spring Boot 3.x, Spring Web, Validation, Security, Spring Data JPA, MySQL, Flyway, Maven, JUnit 5, Mockito, Testcontainers, OpenAPI, Docker Compose, GitHub Actions.

## Request flow
HTTP request → authentication/authorization → DTO validation → transactional application service → domain invariants → persistence and audit event → response DTO.

## Cross-cutting API error contract
Handled errors use a stable response containing timestamp, HTTP status, machine-readable code, safe message, and request path. Bean-validation failures map to HTTP 400 / `VALIDATION_ERROR`; status exceptions retain their HTTP status; unexpected exceptions map to HTTP 500 / `INTERNAL_ERROR`. Internal exception messages and stack traces are not returned to clients.

## Runtime profiles
- `local` is the default developer profile and uses application-level INFO logging.
- `test` uses an ephemeral server port, restricted actuator exposure, and WARN-level root logging.
- Secrets and environment-specific infrastructure values must be injected externally, never committed.

## Design constraints
Controllers contain no business rules. DTOs are separate from JPA entities. Authorization is server-side. A request-supplied tenant or supplier identifier is never proof of ownership. Money uses BigDecimal and explicit currency. State transitions are explicit. Audit data excludes passwords and tokens. Database migrations are the schema source of truth.

## Security limitations at this milestone
The global handler sanitizes error responses; it does not provide authentication, authorization, tenant isolation, rate limiting, or audit recording. Those controls remain later milestones. No real customer data, payment rails, bank connectivity, or sanctions services are used.
