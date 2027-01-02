# 30-Day Delivery Plan

Daily engineering slot: one hour, scheduled between 10:00 AM and 4:00 PM IST.

| Day | Focus | Deliverable |
|---:|---|---|
| 1 | BRD, scope, stories, risks, architecture, test approach | Baseline documentation |
| 2 | Maven, Java 21, Spring Boot skeleton, health endpoint | Buildable app |
| 3 | Package boundaries, profiles, API error contract | Modular foundation |
| 4 | MySQL and Docker Compose | Local database |
| 5 | Flyway and initial schema | Versioned migrations |
| 6 | User and role model | Identity domain |
| 7 | Password hashing and authentication | Login API |
| 8 | JWT validation and role authorization | Protected endpoints |
| 9 | Supplier model and lifecycle | Supplier APIs |
| 10 | Ownership/tenant checks | Isolation tests |
| 11 | PO aggregate and line items | PO APIs |
| 12 | PO state transitions and validation | Procurement rules |
| 13 | Invoice aggregate and submission | Invoice API |
| 14 | Duplicate invoice protection | Uniqueness tests |
| 15 | PO/invoice matching engine | Mismatch reason codes |
| 16 | Exception model and queue | Exception APIs |
| 17 | Maker-checker review workflow | Reviewer actions |
| 18 | Approval/rejection workflow | Approver actions |
| 19 | Segregation-of-duties enforcement | Self-approval tests |
| 20 | Synthetic compliance screening adapter | Simulated screening |
| 21 | Compliance review and disposition | Manual review workflow |
| 22 | Audit event model and service | Audit trail |
| 23 | Reporting queries and dashboard APIs | Operations metrics |
| 24 | API docs and pagination | OpenAPI contract |
| 25 | Integration and end-to-end tests | Workflow test suite |
| 26 | Security tests and dependency checks | Security gate |
| 27 | CI pipeline, Docker image, run docs | Repeatable build |
| 28 | Refactor, review, defect fixes | Stabilized MVP |
| 29 | Demo data, architecture diagram, screenshots | Portfolio presentation |
| 30 | Release checklist, docs, retrospective | MVP release candidate |

## Sprint progress
- [x] Day 1 foundation documents and Day 2 Spring Boot bootstrap.
- [x] Day 3 shared error response, centralized exception handling, focused HTTP error tests, and local/test runtime profiles. Java CI passed on the merged baseline.
- [ ] Day 4 MySQL 8.4 Compose service, loopback-only port binding, persistent volume, health check, environment-based local datasource, and isolated H2 test datasource. PR CI passed; Docker Compose/MySQL smoke test is deferred to the consolidated local verification after the 30-day implementation.
- [x] Day 5 Flyway dependency, V1 identity schema, migration history assertion, unique username and foreign-key negative tests. Push CI #21 and PR CI #22 passed for the Day 5 commit; real MySQL smoke verification is deferred to the final consolidated local checkout.
- [x] Day 6 immutable User and Role domain records, role catalogue, normalization and validation, immutable/idempotent role assignment/removal, and negative unit tests. Push CI #34 and PR CI #35 passed for the Day 6 branch head.
- [x] Day 7 BCrypt password hashing (cost 12 in application config), 12–72 UTF-8-byte password bounds, credential authentication behind a read-only user lookup port, normalized usernames, generic credential failures, dummy BCrypt comparison for missing accounts, disabled-user rejection, and negative unit tests. Day 7 push CI #51 and PR CI #52 passed for commit c515bf7138f6be506026d7ce84c73a96f0af68d1.
- Next target: Day 8 JWT issuance/validation and server-side role authorization, after adding persistence adapter and login endpoint decisions to the implementation plan.

## Daily one-hour loop
10 min review yesterday's work and acceptance criteria; 10 min design/threat/test refinement; 30 min implementation and tests; 10 min checks, docs, and feature-branch commit.

## Delivery rules
All feature work stays on feature/day-01-foundation; keep pull requests open and do not merge until the full 30-day project is complete and the consolidated local verification is approved. One logical change per commit. PRs include scope, implementation notes, tests, security impact, and limitations. No credentials, real customer data, or fabricated metrics. Carry unfinished work forward rather than rushing unsafe changes.
