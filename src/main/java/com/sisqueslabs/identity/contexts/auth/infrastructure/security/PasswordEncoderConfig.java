package com.sisqueslabs.identity.contexts.auth.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * The transport/application layer uses this to build a {@code HashedPassword} before dispatching
 * {@code RegisterAccountCommand} — see that command's class doc for why hashing can't happen
 * inside {@code AccountAggregate} itself.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
