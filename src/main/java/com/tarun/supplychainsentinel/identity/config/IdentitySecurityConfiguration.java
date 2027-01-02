package com.tarun.supplychainsentinel.identity.config;

import com.tarun.supplychainsentinel.identity.application.PasswordCredentialService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class IdentitySecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    PasswordCredentialService passwordCredentialService(PasswordEncoder passwordEncoder) {
        return new PasswordCredentialService(passwordEncoder);
    }
}
