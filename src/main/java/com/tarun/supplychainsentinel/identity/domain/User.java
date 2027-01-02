package com.tarun.supplychainsentinel.identity.domain;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Immutable identity aggregate. This model contains no persistence or web concerns;
 * authorization decisions must still be enforced by server-side application services.
 */
public record User(
        UUID id,
        String username,
        String email,
        String passwordHash,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt,
        Set<Role> roles
) {
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("[a-z0-9][a-z0-9._-]{2,99}");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public User {
        Objects.requireNonNull(id, "User id is required");
        Objects.requireNonNull(createdAt, "User creation time is required");
        Objects.requireNonNull(updatedAt, "User update time is required");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("User update time cannot be before creation time");
        }

        username = Objects.requireNonNull(username, "Username is required")
                .trim().toLowerCase(java.util.Locale.ROOT);
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("Username must be 3 to 100 lowercase letters, digits, dots, underscores or hyphens");
        }

        email = Objects.requireNonNull(email, "Email is required")
                .trim().toLowerCase(java.util.Locale.ROOT);
        if (email.length() > 190 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Email address is invalid or exceeds 190 characters");
        }

        passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required").trim();
        if (passwordHash.isEmpty() || passwordHash.length() > 255) {
            throw new IllegalArgumentException("Password hash must contain 1 to 255 characters");
        }

        Objects.requireNonNull(roles, "Roles are required");
        Set<Role> copiedRoles = Set.copyOf(roles);
        Set<UUID> roleIds = new HashSet<>();
        for (Role role : copiedRoles) {
            if (!roleIds.add(role.id())) {
                throw new IllegalArgumentException("A role id can only be assigned once");
            }
        }
        roles = copiedRoles;
    }

    /** Returns a new aggregate with the role assigned; repeated assignment is idempotent. */
    public User assignRole(Role role, Instant changedAt) {
        Objects.requireNonNull(role, "Role is required");
        validateChangeTime(changedAt);
        for (Role assigned : roles) {
            if (assigned.id().equals(role.id())) {
                if (!assigned.equals(role)) {
                    throw new IllegalArgumentException("Role id already exists with different role details");
                }
                return this;
            }
        }
        Set<Role> updatedRoles = new HashSet<>(roles);
        updatedRoles.add(role);
        return new User(id, username, email, passwordHash, enabled,
                createdAt, changedAt, updatedRoles);
    }

    /** Returns a new aggregate with the role removed; removing an absent role is idempotent. */
    public User removeRole(UUID roleId, Instant changedAt) {
        Objects.requireNonNull(roleId, "Role id is required");
        validateChangeTime(changedAt);
        Set<Role> updatedRoles = new HashSet<>(roles);
        boolean removed = updatedRoles.removeIf(role -> role.id().equals(roleId));
        if (!removed) {
            return this;
        }
        return new User(id, username, email, passwordHash, enabled,
                createdAt, changedAt, updatedRoles);
    }

    private void validateChangeTime(Instant changedAt) {
        Objects.requireNonNull(changedAt, "Change time is required");
        if (changedAt.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Change time cannot be before the current update time");
        }
    }
}
