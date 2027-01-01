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
- [x] Day 3 shared error response, centralized exception handling, focused HTTP error tests, and local/test runtime profiles. GitHub Actions run #15 passed on the merge commit.
- [ ] Day 4 MySQL 8.4 Compose service, loopback-only port binding, persistent volume, health check, environment-based local datasource, and isolated H2 test datasource. Implementation pushed; CI and local Docker verification pending.
- Next target after Day 4 verification: Day 5 Flyway and initial versioned schema.

## Daily one-hour loop
10 min review yesterday's work and acceptance criteria; 10 min design/threat/test refinement; 30 min implementation and tests; 10 min checks, docs, and feature-branch commit.

## Delivery rules
All feature work stays on feature branches; never push project changes directly to main. One logical change per commit. PRs include scope, implementation notes, tests, security impact, and limitations. No credentials, real customer data, or fabricated metrics. Carry unfinished work forward rather than rushing unsafe changes.
