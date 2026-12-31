package com.tarun.supplychainsentinel.platform.health;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HealthControllerTest {
    private final HealthController controller = new HealthController();

    @Test
    void healthResponseReportsServiceAsUp() {
        Map<String, String> response = controller.health();
        assertThat(response)
                .containsEntry("status", "UP")
                .containsEntry("service", "supplychain-sentinel")
                .containsKey("timestamp");
    }
}
