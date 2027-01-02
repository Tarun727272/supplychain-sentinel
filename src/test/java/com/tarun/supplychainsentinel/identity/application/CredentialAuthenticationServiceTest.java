package com.tarun.supplychainsentinel.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.tarun.supplychainsentinel.identity.domain.Role;
import com.tarun.supplychainsentinel.identity.domain.RoleCode;
import com.tarun.supplychainsentinel.identity.domain.User;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class CredentialAuthenticationServiceTest {
    private UserLookupPort userLookupPort;
    private CredentialAuthenticationService service;
    private String encodedPassword;
    private User enabledUser;

    @BeforeEach
    void setUp() {
        userLookupPort = mock(UserLookupPort.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
        encodedPassword = encoder.encode("correct-horse-battery");
        service = new CredentialAuthenticationService(userLookupPort, encoder);
        Instant now = Instant.parse("2027-01-02T08:00:00Z");
        Role role = new Role(UUID.randomUUID(), RoleCode.BUYER_OPERATOR, "Buyer operations", now);
        enabledUser = new User(UUID.randomUUID(), "buyer.one", "buyer@example.test",
                encodedPassword, true, now, now, Set.of(role));
    }

    @Test
    void authenticatesNormalizedUsernameWithValidPassword() {
        when(userLookupPort.findByUsername("buyer.one")).thenReturn(Optional.of(enabledUser));

        assertThat(service.authenticate(" BUYER.ONE ", "correct-horse-battery".toCharArray()))
                .contains(enabledUser);
        verify(userLookupPort).findByUsername("buyer.one");
    }

    @Test
    void returnsSameGenericFailureForUnknownUserAndWrongPassword() {
        when(userLookupPort.findByUsername("missing.user")).thenReturn(Optional.empty());
        when(userLookupPort.findByUsername("buyer.one")).thenReturn(Optional.of(enabledUser));

        assertThat(service.authenticate("missing.user", "wrong-password".toCharArray())).isEmpty();
        assertThat(service.authenticate("buyer.one", "wrong-password".toCharArray())).isEmpty();
        assertThat(service.invalidCredentialsMessage()).isEqualTo("Invalid username or password");
    }

    @Test
    void rejectsDisabledAccountEvenWithCorrectPassword() {
        User disabled = new User(enabledUser.id(), enabledUser.username(), enabledUser.email(),
                encodedPassword, false, enabledUser.createdAt(), enabledUser.updatedAt(), enabledUser.roles());
        when(userLookupPort.findByUsername("buyer.one")).thenReturn(Optional.of(disabled));

        assertThat(service.authenticate("buyer.one", "correct-horse-battery".toCharArray())).isEmpty();
    }

    @Test
    void rejectsMissingCredentialsWithoutLookingUpAnAccount() {
        assertThat(service.authenticate(" ", "correct-horse-battery".toCharArray())).isEmpty();
        assertThat(service.authenticate("buyer.one", null)).isEmpty();
        verifyNoInteractions(userLookupPort);
    }
}
