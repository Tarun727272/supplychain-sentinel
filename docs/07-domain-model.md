# Initial Domain Model

## Aggregates
- User: id, email, passwordHash, status, role assignments.
- Supplier: id, legalName, externalReference, status, createdAt.
- PurchaseOrder: id, supplierId, orderNumber, currency, status, lines.
- PurchaseOrderLine: id, sku, description, orderedQuantity, unitPrice.
- Invoice: id, supplierId, purchaseOrderId, normalizedInvoiceNumber, currency, amount, status, submittedAt.
- InvoiceLine: id, purchaseOrderLineId, quantity, unitPrice, lineTotal.
- Exception: id, invoiceId, type, severity, reasonCode, status, resolvedBy.
- Approval: id, invoiceId, stage, decision, actorId, reason, decidedAt.
- ScreeningAlert: id, supplierId, sourceType, matchedReference, riskLevel, disposition.
- AuditEvent: id, actorId, action, entityType, entityId, correlationId, outcome, occurredAt.

## Initial states
Supplier: PENDING → ACTIVE / REJECTED → SUSPENDED.
PO: DRAFT → APPROVED → PARTIALLY_INVOICED → CLOSED / CANCELLED.
Invoice: SUBMITTED → UNDER_REVIEW → MANUAL_REVIEW / REJECTED / APPROVED → PAYMENT_READY.
Exception: OPEN → INVESTIGATING → RESOLVED / ACCEPTED_RISK.

Transitions require explicit domain rules and permissions. Refine state names during implementation.
