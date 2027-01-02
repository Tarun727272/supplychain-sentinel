package com.tarun.supplychainsentinel.platform.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class FlywayMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Flyway flyway;

    @Test
    void appliesInitialIdentitySchemaAndRecordsMigration() {
        assertThat(flyway.info().applied())
                .extracting("version")
                .extracting(Object::toString)
                .contains("1");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                        + "WHERE TABLE_NAME IN ('APP_USER', 'APP_ROLE', 'USER_ROLE')",
                Integer.class))
                .isEqualTo(3);
    }

    @Test
    void rejectsDuplicateUsernamesAtDatabaseBoundary() {
        String userId = UUID.randomUUID().toString();
        jdbcTemplate.update(
                "INSERT INTO app_user (id, username, email, password_hash) VALUES (?, ?, ?, ?)",
                userId, "duplicate-user", userId + "@example.test", "{bcrypt}synthetic-hash");

        String secondId = UUID.randomUUID().toString();
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO app_user (id, username, email, password_hash) VALUES (?, ?, ?, ?)",
                secondId, "duplicate-user", secondId + "@example.test", "{bcrypt}synthetic-hash"))
                .isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
    }

    @Test
    void rejectsRoleAssignmentForMissingUser() {
        String roleId = UUID.randomUUID().toString();
        jdbcTemplate.update(
                "INSERT INTO app_role (id, role_code, description) VALUES (?, ?, ?)",
                roleId, "TEST_ROLE", "Synthetic test role");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO user_role (user_id, role_id) VALUES (?, ?)",
                UUID.randomUUID().toString(), roleId))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
