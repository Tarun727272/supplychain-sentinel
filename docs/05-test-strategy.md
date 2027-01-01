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

## Critical scenarios
- Duplicate invoice submitted concurrently.
- Invoice references a PO owned by another supplier.
- Currency mismatch; quantity or price outside tolerance.
- Invoice from inactive supplier.
- Submitter attempts approval.
- Reviewer invokes approver-only action.
- Compliance flag remains unresolved.
- Rejected invoice attempts APPROVED transition.
- Supplier enumerates another supplier's identifiers.
- Invalid/expired token or missing role.
- Audit event exists for successful and rejected privileged operations.

## Quality gates
Build and unit tests pass on every PR. Integration tests run against MySQL/Testcontainers. Security-critical tests are not skipped without documented reason. Coverage is tracked as a trend and does not replace business-rule coverage.
