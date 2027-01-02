package com.tarun.supplychainsentinel.identity.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable role definition. Role assignment is owned by the User aggregate. */
public record Role(
        UUID id,
        RoleCode code,
        String description,
        Instant createdAt
) {
    public Role {
        Objects.requireNonNull(id, "Role id is required");
        Objects.requireNonNull(code, "Role code is required");
        Objects.requireNonNull(createdAt, "Role creation time is required");
        description = Objects.requireNonNull(description, "Role description is required").trim();
        if (description.isEmpty() || description.length() > 255) {
            throw new IllegalArgumentException("Role description must contain 1 to 255 characters");
        }
    }
}
