package com.tarun.supplychainsentinel.platform.api.error;

import java.time.Instant;

/** Stable, non-sensitive error representation returned by REST endpoints. */
public record ApiError(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path
) {
}
