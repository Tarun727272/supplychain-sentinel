# Threat Model and Security Requirements

## Assets
Credentials, roles, supplier records, POs, invoices, approval decisions, compliance dispositions, and audit history.

## Trust boundaries
API client → Spring Security filter chain → application services → persistence. CI secrets and deployment credentials are separate trust domains.

## Threats and controls
| Threat | Example | Planned control |
|---|---|---|
| Broken object authorization | Supplier changes invoice ID to access another supplier | Ownership checks in every use case; negative tests |
| Broken function authorization | Supplier invokes finance approval endpoint | Deny-by-default route policy and method authorization |
| Credential compromise | Password guessing or leaked password | Password hashing, generic errors, no secret logging |
| Approval abuse | Submitter approves own invoice | Maker-checker invariant in domain service |
| Duplicate payment risk | Same invoice submitted twice | Unique normalized supplier/invoice key |
| Injection | Malicious query input | Parameterized queries and validation |
| Token misuse | Cross-site authenticated request | Stateless API design, CORS allowlist, token review |
| Data leakage | Stack trace or token in response/log | Centralized safe errors and log redaction |
| Audit tampering | Privileged user alters business history | Append-only application interface and integrity tests |
| Dependency compromise | Vulnerable library or workflow action | Dependency scanning, pinned actions, minimal permissions |

## Security acceptance gates
Every protected endpoint has authorization tests; cross-supplier access is denied; secrets are environment-injected; errors expose no stack traces or SQL; privileged transitions generate audit events; CI includes dependency and secret scanning where supported.

## Limitations
This is an educational threat model, not a penetration test, compliance audit, or proof of production security. No real sanctions data or payment execution is integrated.
