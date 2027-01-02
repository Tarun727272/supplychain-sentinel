package com.tarun.supplychainsentinel.identity.application;

import com.tarun.supplychainsentinel.identity.domain.User;
import java.util.Optional;

/** Read-only application boundary used by credential authentication. */
public interface UserLookupPort {
    Optional<User> findByUsername(String normalizedUsername);
}
