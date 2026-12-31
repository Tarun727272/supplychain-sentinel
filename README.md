# SupplyChain Sentinel

**Enterprise B2B supply-chain risk, invoice reconciliation, approval governance, and audit platform.**

30-day portfolio MVP | Java 21 · Spring Boot · REST · MySQL (planned) · Security · Automated Testing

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
- [ ] Day 3: shared API error contract, package boundaries, and runtime profiles (implementation pushed; CI verification pending)
- [ ] Authentication, roles, and supplier isolation
- [ ] Procurement and invoice lifecycle
- [ ] Reconciliation and exception workflow
- [ ] Maker-checker approval controls
- [ ] Simulated compliance screening
- [ ] Audit and reporting modules

## Technology
Java 21, Spring Boot 3.x, Maven, Spring Web, Validation, Actuator. Planned: Spring Security, JPA, MySQL, Flyway, OpenAPI, JUnit 5, Mockito, Testcontainers, Docker, GitHub Actions.

## Run locally
Requires JDK 21 and Maven 3.9+.
- Tests: `mvn clean test`
- Verify: `mvn clean verify`
- Start: `mvn spring-boot:run`
- Health: `GET http://localhost:8080/api/v1/health`

## Repository map
- `docs/` — requirements, stories, architecture, threat model, test strategy, delivery plan, domain model.
- `src/main/java/` — application code.
- `src/test/java/` — automated tests.

## Security and data boundaries
All sample data is synthetic. No real payment rails, banks, sanctions/watchlists, or employer/customer systems are connected. Compliance screening is a configurable simulation, not legal screening or certification. Never commit credentials; use environment variables and keep local .env files untracked.

## Engineering workflow
Work is delivered through feature branches and pull requests. Commits describe intent and implementation. Pull requests include tests, security impact, and known limitations. Main is reserved for reviewed, stable changes.

## Project documentation
- [Business Requirements](docs/01-business-requirements.md)
- [User Stories and Acceptance Criteria](docs/02-user-stories-and-acceptance.md)
- [Architecture](docs/03-architecture.md)
- [Threat Model](docs/04-threat-model.md)
- [Test Strategy](docs/05-test-strategy.md)
- [30-Day Plan](docs/06-30-day-plan.md)
- [Domain Model](docs/07-domain-model.md)
