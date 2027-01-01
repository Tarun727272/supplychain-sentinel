# User Stories and Acceptance Criteria

## Identity and supplier access
- US-01: A user authenticates to access protected operations. Valid credentials return a short-lived token; invalid credentials return generic 401; passwords are never returned or logged.
- US-02: An administrator assigns least-privilege roles. Only administrators can change roles; unauthorized attempts return 403 and are audited.
- US-03: A supplier accesses only its own organization data. Changing a resource ID must not expose another supplier's data.

## Purchase orders
- US-04: A buyer operator creates a PO with supplier, currency, and line items. Required fields are validated; negative quantities/prices are rejected.
- US-05: Finance reviews PO state and remaining quantities. Buyer-side data is role-protected.

## Invoice controls
- US-06: A supplier submits an invoice against an approved PO. Supplier ownership and PO state are checked server-side; duplicate supplier/invoice-number pairs are blocked.
- US-07: A reviewer sees line-level mismatch findings. Supplier, currency, quantity, unit price, and total comparisons return stable reason codes.
- US-08: A reviewer places an invoice on hold with a mandatory reason. Held invoices cannot be approved.

## Approval governance
- US-09: A reviewer records a review decision. The submitter cannot approve the same invoice; decisions are append-only.
- US-10: An approver approves or rejects an eligible invoice. Approval requires completed review and no blocking exception; rejection requires a reason.

## Compliance and audit
- US-11: A compliance analyst reviews synthetic screening alerts. Alerts are labelled simulated; only compliance roles can record dispositions.
- US-12: An auditor queries audit history. Auditor access is read-only; events include actor, timestamp, entity, action, and correlation ID.

## Operations
- US-13: An operations lead views counts by invoice state and exception type. Metrics derive from persisted records and respect tenant scope.
- US-14: A developer runs the application and tests from a clean checkout using documented commands.

## Definition of Done
Acceptance criteria implemented and tested; validation and authorization enforced server-side; API contract and docs updated; no secrets or real customer data committed; feature branch commit has a descriptive message.
