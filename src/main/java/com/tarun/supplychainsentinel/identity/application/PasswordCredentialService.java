package com.tarun.supplychainsentinel.identity.application;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Owns password hashing and verification; raw passwords are never persisted or logged. */
public final class PasswordCredentialService {
    private static final int MIN_PASSWORD_BYTES = 12;
    private static final int MAX_BCRYPT_BYTES = 72;

    private final PasswordEncoder passwordEncoder;

    public PasswordCredentialService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "Password encoder is required");
    }

    public String hash(char[] rawPassword) {
        validate(rawPassword);
        return passwordEncoder.encode(new String(rawPassword));
    }

    public boolean matches(char[] rawPassword, String encodedPassword) {
        if (rawPassword == null || rawPassword.length == 0
                || encodedPassword == null || encodedPassword.isBlank()) {
            return false;
        }
        if (utf8Length(rawPassword) > MAX_BCRYPT_BYTES) {
            return false;
        }
        return passwordEncoder.matches(new String(rawPassword), encodedPassword);
    }

    private void validate(char[] rawPassword) {
        Objects.requireNonNull(rawPassword, "Password is required");
        if (rawPassword.length == 0) {
            throw new IllegalArgumentException("Password must not be empty");
        }
        int bytes = utf8Length(rawPassword);
        if (bytes < MIN_PASSWORD_BYTES || bytes > MAX_BCRYPT_BYTES) {
            throw new IllegalArgumentException("Password must contain 12 to 72 UTF-8 bytes");
        }
    }

    private int utf8Length(char[] value) {
        return new String(value).getBytes(StandardCharsets.UTF_8).length;
    }
}
