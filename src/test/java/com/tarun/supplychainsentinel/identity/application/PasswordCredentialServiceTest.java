package com.tarun.supplychainsentinel.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordCredentialServiceTest {
    private PasswordCredentialService service;

    @BeforeEach
    void setUp() {
        service = new PasswordCredentialService(new BCryptPasswordEncoder(4));
    }

    @Test
    void hashesPasswordAndVerifiesOnlyMatchingPassword() {
        char[] password = "correct-horse-battery".toCharArray();
        String hash = service.hash(password);

        assertThat(hash).startsWith("$2a$");
        assertThat(hash).isNotEqualTo(new String(password));
        assertThat(service.matches(password, hash)).isTrue();
        assertThat(service.matches("incorrect-password".toCharArray(), hash)).isFalse();
    }

    @Test
    void rejectsPasswordsBelowMinimumLength() {
        assertThatThrownBy(() -> service.hash("short".toCharArray()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsPasswordsOverBcryptUtf8Limit() {
        assertThatThrownBy(() -> service.hash("a".repeat(73).toCharArray()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullAndEmptyPasswords() {
        assertThatThrownBy(() -> service.hash(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.hash(new char[0])).isInstanceOf(IllegalArgumentException.class);
        assertThat(service.matches(null, "$2a$")).isFalse();
        assertThat(service.matches(new char[0], "$2a$")).isFalse();
    }
}
