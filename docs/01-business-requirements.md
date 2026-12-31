# Business Requirements Document

## Purpose
SupplyChain Sentinel is a synthetic-data B2B operations control platform. It helps buyer finance and operations teams identify supplier, purchase-order (PO), invoice, and payment-control exceptions before approval.

## Business problem
B2B purchasing spans supplier onboarding, PO creation, goods/service confirmation, invoice submission, review, and payment authorization. Fragmented controls can permit duplicate invoices, mismatched amounts, unauthorized approvals, weak audit trails, and inconsistent compliance review.

## Objectives
- Centralize supplier, PO, invoice, and approval records.
- Detect duplicate invoices and PO/invoice mismatches deterministically.
- Enforce role separation and maker-checker approval.
- Route configurable compliance flags to a human review queue.
- Preserve traceable audit events for sensitive actions.
- Expose operational metrics for unresolved exceptions.

## Stakeholders
Supplier user; buyer operator; finance reviewer; finance approver; compliance analyst; read-only auditor; platform administrator.

## MVP scope
1. Authentication and role-based authorization.
2. Supplier registration and approval state.
3. Purchase-order lifecycle and line items.
4. Invoice submission, validation, and duplicate detection.
5. PO/invoice comparison for supplier, currency, quantity, unit price, and total.
6. Maker-checker approval with self-approval prevention.
7. Configurable compliance flags using synthetic fixtures.
8. Audit events for security- and money-sensitive transitions.
9. Exception queue and basic dashboard metrics.
10. Unit, integration, API, and security tests.

## Out of scope
Real payment execution, bank connectivity, real sanctions/watchlist data, legal compliance certification, production identity verification, OCR/ML fraud scoring, multi-region deployment, and regulatory certification.

## Business rules
- Only ACTIVE suppliers can submit invoices.
- An invoice must reference an approved PO belonging to that supplier.
- Invoice currency must match PO currency.
- Duplicate detection uses supplier plus normalized invoice number.
- Quantity and unit-price deviations beyond configured tolerances create exceptions.
- An invoice submitter cannot approve the same invoice.
- Approval requires completed review and no unresolved blocking exception.
- Compliance flags require an authorized analyst disposition.
- Rejected invoices cannot move to approval or payment-ready state.
- Privileged transitions record actor, action, entity, timestamp, correlation ID, and outcome.

## Success measures
Every business rule has automated coverage; cross-supplier access is denied; privileged transitions produce audit events; synthetic mismatch fixtures are detected; CI validates every pull request.

## Assumptions and risks
All people, organizations, invoices, and screening data are synthetic. Tolerances are configurable, not universal accounting rules. This is a portfolio system, not a production financial-control certification. Scope creep is controlled by protecting the 30-day MVP boundary.
