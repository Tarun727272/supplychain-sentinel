# Threat Model and Security Requirements

## Assets
Credentials, roles, supplier records, POs, invoices, approval decisions, compliance dispositions, and audit history.

## Trust boundaries
API client → Spring Security filter chain → application services → persistence. CI secrets and deployment credentials are separate trust domains. Local developer host → Docker Compose network → MySQL container is a separate development-only boundary.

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
| Local database exposure | MySQL port is reachable from an untrusted network | Bind host port to 127.0.0.1; do not expose the local database remotely |
| Credential over-privilege | Application connects as MySQL root | Use a dedicated application database account; reserve root for administration |

## Day 4 database safeguards
- MySQL is a local-only development dependency, not a production deployment template.
- Compose requires credentials through environment interpolation; no passwords are embedded in the Compose file.
- .env is ignored by Git; .env.example contains clearly marked disposable placeholders only.
- The application datasource uses the non-root application account and a bounded connection pool.
- Automated tests use an isolated in-memory H2 database and do not read local credentials.
- The local JDBC URL disables TLS only for the loopback-bound developer database. Remote/shared deployments must use TLS and managed secret injection.
- The named volume preserves data across normal container stops. Deleting it is a destructive local operation and is not part of the standard stop instructions.

## Security acceptance gates
Every protected endpoint has authorization tests; cross-supplier access is denied; secrets are environment-injected; errors expose no stack traces or SQL; privileged transitions generate audit events; CI includes dependency and secret scanning where supported.

## Limitations
This is an educational threat model, not a penetration test, compliance audit, or proof of production security. The Day 4 local database configuration does not provide production TLS, backup, monitoring, or managed secret storage. No real sanctions data or payment execution is integrated.


## Day 7 credential controls
- Passwords are hashed with BCrypt (cost 12 in application configuration); never store or log raw credentials.
- The password policy limits input to 12–72 UTF-8 bytes to avoid BCrypt's 72-byte truncation behavior.
- Unknown-user and invalid-credential outcomes use a generic response; a dummy BCrypt comparison is used when no account is found or credentials are malformed.
- Disabled accounts are rejected even when the supplied password is correct.
- The credential service depends on a read-only user lookup port and does not trust roles from a request.
- This milestone does not provide login HTTP routes, rate limiting, account lockout, MFA, JWT issuance, or authorization. Those remain explicit follow-up controls; generic messages and dummy comparison alone do not prevent brute force or guarantee constant-time behavior.
