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

## Technology baseline
Java 21, Spring Boot 3.x, Spring Web, Validation, Security, Spring Data JPA, MySQL, Flyway, Maven, JUnit 5, Mockito, Testcontainers, OpenAPI, Docker Compose, GitHub Actions.

## Request flow
HTTP request → authentication/authorization → DTO validation → transactional application service → domain invariants → persistence and audit event → response DTO.

## Design constraints
Controllers contain no business rules. DTOs are separate from JPA entities. Authorization is server-side. Money uses BigDecimal and explicit currency. State transitions are explicit. Audit data excludes passwords and tokens. Database migrations are the schema source of truth.
