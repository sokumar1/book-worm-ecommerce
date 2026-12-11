package com.bookworm.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bookworm.jwt")
public record JwtProperties(String secret, String issuer, Duration expiration) {

    public JwtProperties {
        if (secret == null || secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("bookworm.jwt.secret must be at least 32 bytes (256 bits)");
        }
        if (expiration == null) {
            expiration = Duration.ofHours(2);
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "bookworm";
        }
    }
}
