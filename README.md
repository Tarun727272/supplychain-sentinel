# SupplyChain Sentinel

**Enterprise B2B supply-chain risk, invoice reconciliation, approval governance, and audit platform.**

30-day portfolio MVP | Java 21 · Spring Boot · REST · MySQL · Flyway · Security · Automated Testing

SupplyChain Sentinel models a buyer/supplier workflow from supplier onboarding and purchase orders through invoice validation, exception review, approval governance, and audit reporting.

## Five problem areas
1. Supplier identity and access risk.
2. Purchase-order and invoice mismatch detection.
3. Duplicate invoice and payment approval abuse prevention.
4. Configurable compliance screening and human review.
5. Operational visibility and auditable decision history.

## Current implementation
- [x] Business requirements and MVP boundaries
- [x] User stories and acceptance criteria
- [x] Architecture and domain model drafts
- [x] Threat model and security requirements
- [x] Test strategy and 30-day delivery plan
- [x] Spring Boot application bootstrap and health endpoint
- [x] Day 3: shared API error contract, package boundaries, runtime profiles
- [ ] Day 4: MySQL Docker Compose and datasource configuration (Docker smoke test deferred to final consolidated local verification)
- [x] Day 5: Flyway V1 identity schema and migration/constraint tests (push CI #21 and PR CI #22 passed)
- [x] Day 6: immutable user and role domain model, role-assignment invariants, validation and negative unit tests
- [x] Day 7: BCrypt password hashing, bounded password policy, credential authentication application service, generic failures, disabled-account rejection and negative tests (push CI #51 and PR CI #52 passed)

- [ ] Day 8: JWT validation and role authorization
- [ ] Supplier onboarding and tenant isolation
- [ ] Procurement and invoice lifecycle
- [ ] Reconciliation and exception workflow
- [ ] Maker-checker approval controls
- [ ] Simulated compliance screening
- [ ] Audit and reporting modules

## Technology
Java 21, Spring Boot 3.4.1, Maven, Spring Web, Validation, Actuator, JDBC, Spring Security Crypto (BCrypt), Flyway, MySQL 8.4, H2 (test profile). Planned: Spring Security filter-chain/JWT authorization, Spring Data JPA, OpenAPI, Testcontainers, Docker, GitHub Actions.

## Run locally
Requires JDK 21, Maven 3.9+, and Docker Desktop / Docker Engine with the Compose plugin.

1. Copy .env.example to .env.
2. Replace DB_PASSWORD and DB_ROOT_PASSWORD with unique local-only values. Do not commit .env.
3. Start MySQL: `docker compose up -d mysql`.
4. Check readiness: `docker compose ps` (wait until MySQL is healthy).
5. Run tests: `mvn clean test` (the test profile uses isolated in-memory H2; Flyway migrations run against H2).
6. Verify: `mvn clean verify`.
7. Start the application: `mvn spring-boot:run`.
8. Health: GET http://localhost:8080/api/v1/health.
9. Stop MySQL without deleting its data: `docker compose down`.

The database port is bound to 127.0.0.1 only. The application uses the least-privilege sentinel_app database account; the root account is reserved for container initialization/administration. The named volume persists data between container restarts. Do not use `docker compose down -v` unless you intentionally want to delete the local database volume.

## Repository map
- docs/ — requirements, stories, architecture, threat model, test strategy, delivery plan, domain model.
- src/main/java/ — application code, including the identity domain model.
- src/main/resources/db/migration/ — ordered Flyway schema migrations.
- src/test/java/ — automated tests.
- compose.yaml — local MySQL infrastructure.

## Security and data boundaries
All sample data is synthetic. No real payment rails, banks, sanctions/watchlists, or employer/customer systems are connected. Compliance screening is a configurable simulation, not legal screening or certification. Credentials are injected through an ignored local .env file; use unique local values and a secrets manager for shared environments. The Compose database port is loopback-only. The local profile disables MySQL TLS because the service is bound to the local host; this configuration is not suitable for remote or production deployments. Tests use H2 and never require developer MySQL credentials. V1 creates no users or privileged roles and does not implement authentication. The Day 6 domain model validates identity data and role assignments but is not an authorization boundary. Day 7 adds BCrypt password hashing and a credential-authentication application service behind a user-lookup port; no HTTP login endpoint or persistent user adapter is exposed yet. Credential authentication is not route authorization; JWT and server-side role enforcement are later milestones.

## Engineering workflow
Work is delivered through feature branches and pull requests. Commits describe intent and implementation. Pull requests include tests, security impact, and known limitations. Keep project PRs open until the complete 30-day implementation and consolidated local verification are complete; do not merge individual day-level changes.

## Project documentation
- [Business Requirements](docs/01-business-requirements.md)
- [User Stories and Acceptance Criteria](docs/02-user-stories-and-acceptance.md)
- [Architecture](docs/03-architecture.md)
- [Threat Model](docs/04-threat-model.md)
- [Test Strategy](docs/05-test-strategy.md)
- [30-Day Plan](docs/06-30-day-plan.md)
- [Domain Model](docs/07-domain-model.md)
