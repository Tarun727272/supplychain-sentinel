package com.tarun.supplychainsentinel.identity.application;

import com.tarun.supplychainsentinel.identity.domain.User;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Authenticates a username/password pair without revealing whether an account exists,
 * is disabled, or has an incorrect password. Authorization is deliberately separate.
 */
public final class CredentialAuthenticationService {
    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid username or password";

    private final UserLookupPort userLookupPort;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;

    public CredentialAuthenticationService(UserLookupPort userLookupPort,
                                            PasswordEncoder passwordEncoder) {
        this.userLookupPort = Objects.requireNonNull(userLookupPort, "User lookup port is required");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "Password encoder is required");
        // A one-time dummy hash keeps the unknown-user path doing a password-hash comparison.
        this.dummyPasswordHash = passwordEncoder.encode("not-a-real-account-password");
    }

    public Optional<User> authenticate(String username, char[] rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.length == 0
                || new String(rawPassword).getBytes(StandardCharsets.UTF_8).length > 72) {
            passwordEncoder.matches(rawPassword == null ? "" : new String(rawPassword), dummyPasswordHash);
            return Optional.empty();
        }

        String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
        Optional<User> candidate = userLookupPort.findByUsername(normalizedUsername);
        String encodedPassword = candidate.map(User::passwordHash).orElse(dummyPasswordHash);
        boolean passwordMatches = passwordEncoder.matches(new String(rawPassword), encodedPassword);

        if (candidate.isEmpty() || !passwordMatches || !candidate.get().enabled()) {
            return Optional.empty();
        }
        return candidate;
    }

    public String invalidCredentialsMessage() {
        return INVALID_CREDENTIALS_MESSAGE;
    }
}
