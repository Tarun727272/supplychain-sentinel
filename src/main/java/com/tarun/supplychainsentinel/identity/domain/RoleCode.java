package com.tarun.supplychainsentinel.identity.domain;

/** Business roles used by the platform's server-side authorization policies. */
public enum RoleCode {
    PLATFORM_ADMIN,
    BUYER_OPERATOR,
    FINANCE_REVIEWER,
    FINANCE_APPROVER,
    COMPLIANCE_ANALYST,
    AUDITOR,
    SUPPLIER_USER
}
