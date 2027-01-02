package com.tarun.supplychainsentinel.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RoleTest {

    @Test
    void createsRoleAndTrimsDescription() {
        Role role = new Role(UUID.randomUUID(), RoleCode.AUDITOR, "  Read-only audit access  ",
                Instant.parse("2027-01-02T08:00:00Z"));

        assertThat(role.description()).isEqualTo("Read-only audit access");
        assertThat(role.code()).isEqualTo(RoleCode.AUDITOR);
    }

    @Test
    void rejectsBlankDescription() {
        assertThatThrownBy(() -> new Role(UUID.randomUUID(), RoleCode.AUDITOR, "  ",
                Instant.parse("2027-01-02T08:00:00Z")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsMissingRequiredFields() {
        assertThatNullPointerException().isThrownBy(() -> new Role(
                null, RoleCode.AUDITOR, "Read-only audit access",
                Instant.parse("2027-01-02T08:00:00Z")));
        assertThatNullPointerException().isThrownBy(() -> new Role(
                UUID.randomUUID(), null, "Read-only audit access",
                Instant.parse("2027-01-02T08:00:00Z")));
    }
}
