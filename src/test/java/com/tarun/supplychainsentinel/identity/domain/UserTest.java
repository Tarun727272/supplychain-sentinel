package com.tarun.supplychainsentinel.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserTest {

    private static final Instant CREATED = Instant.parse("2027-01-02T08:00:00Z");
    private static final Instant UPDATED = Instant.parse("2027-01-02T08:05:00Z");

    @Test
    void normalizesUsernameAndEmailAndDefensivelyCopiesRoles() {
        User user = user("  Tarun.Dev  ", "  TARUN@EXAMPLE.TEST  ", Set.of());

        assertThat(user.username()).isEqualTo("tarun.dev");
        assertThat(user.email()).isEqualTo("tarun@example.test");
        assertThat(user.roles()).isEmpty();
    }

    @Test
    void defensivelyCopiesRoleCollectionAndExposesAnUnmodifiableSet() {
        Role role = role(UUID.randomUUID(), RoleCode.AUDITOR);
        java.util.Set<Role> initialRoles = new java.util.HashSet<>();
        initialRoles.add(role);
        User user = user("tarun.dev", "tarun@example.test", initialRoles);

        initialRoles.clear();

        assertThat(user.roles()).containsExactly(role);
        assertThatThrownBy(() -> user.roles().add(role))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejectsDuplicateRoleIdsInInitialAssignments() {
        UUID roleId = UUID.randomUUID();
        Role first = role(roleId, RoleCode.AUDITOR);
        Role conflicting = new Role(roleId, RoleCode.PLATFORM_ADMIN,
                "Platform administration", CREATED);

        assertThatThrownBy(() -> user("tarun.dev", "tarun@example.test",
                Set.of(first, conflicting)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void assignsRoleWithoutMutatingOriginalAndRepeatedAssignmentIsIdempotent() {
        User original = user("tarun.dev", "tarun@example.test", Set.of());
        Role role = role(UUID.randomUUID(), RoleCode.BUYER_OPERATOR);

        User assigned = original.assignRole(role, UPDATED);

        assertThat(original.roles()).isEmpty();
        assertThat(assigned.roles()).containsExactly(role);
        assertThat(assigned.updatedAt()).isEqualTo(UPDATED);
        assertThat(assigned.assignRole(role, UPDATED)).isSameAs(assigned);
    }

    @Test
    void removesRoleWithoutMutatingOriginalAndAbsentRemovalIsIdempotent() {
        Role role = role(UUID.randomUUID(), RoleCode.AUDITOR);
        User original = user("tarun.dev", "tarun@example.test", Set.of(role));

        User updated = original.removeRole(role.id(), UPDATED);

        assertThat(original.roles()).containsExactly(role);
        assertThat(updated.roles()).isEmpty();
        assertThat(updated.removeRole(role.id(), UPDATED)).isSameAs(updated);
    }

    @Test
    void rejectsInvalidUsernameEmailAndPasswordHash() {
        assertThatThrownBy(() -> user("ab", "tarun@example.test", Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> user("tarun.dev", "not-an-email", Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new User(UUID.randomUUID(), "tarun.dev",
                "tarun@example.test", " ", true, CREATED, UPDATED, Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullRolesAndInvalidTimestamps() {
        assertThatNullPointerException().isThrownBy(() -> new User(UUID.randomUUID(),
                "tarun.dev", "tarun@example.test", "{bcrypt}synthetic-hash",
                true, CREATED, UPDATED, null));
        assertThatThrownBy(() -> new User(UUID.randomUUID(), "tarun.dev",
                "tarun@example.test", "{bcrypt}synthetic-hash",
                true, UPDATED, CREATED, Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsRoleWithSameIdButConflictingDetails() {
        UUID roleId = UUID.randomUUID();
        Role assigned = role(roleId, RoleCode.AUDITOR);
        Role conflicting = new Role(roleId, RoleCode.PLATFORM_ADMIN,
                "Platform administration", CREATED);
        User user = user("tarun.dev", "tarun@example.test", Set.of(assigned));

        assertThatThrownBy(() -> user.assignRole(conflicting, UPDATED))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private User user(String username, String email, Set<Role> roles) {
        return new User(UUID.randomUUID(), username, email, "{bcrypt}synthetic-hash",
                true, CREATED, CREATED, roles);
    }

    private Role role(UUID id, RoleCode code) {
        return new Role(id, code, code.name().replace('_', ' '), CREATED);
    }
}
