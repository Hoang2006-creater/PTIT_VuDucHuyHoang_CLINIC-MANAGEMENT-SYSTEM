package com.cliniccare.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.cliniccare.config.JwtProperties;
import io.jsonwebtoken.Claims;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private static final String VALID_SECRET =
            "dGVzdC1vbmx5LWVwaGVtZXJhbC1qd3Qtc2VjcmV0LWtleS1mb3ItY2xpbmljY2FyZS1haS10ZXN0cw==";

    @Test
    void generateAndParseToken_shouldPreserveUserClaims() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-08T08:00:00Z"), ZoneOffset.UTC);
        JwtProperties properties = new JwtProperties();
        properties.setSecret(VALID_SECRET);
        properties.setAccessExpirationMs(900_000L);

        JwtTokenProvider provider = new JwtTokenProvider(properties, clock);
        String token = provider.generateAccessToken(99L, "doctor@cliniccare.vn", List.of("ROLE_DOCTOR"));

        assertThat(provider.validateToken(token)).isTrue();
        Claims claims = provider.parseClaims(token);
        assertThat(provider.extractUserId(claims)).isEqualTo(99L);
        assertThat(provider.extractEmail(claims)).isEqualTo("doctor@cliniccare.vn");
        assertThat(provider.extractRoles(claims)).containsExactly("ROLE_DOCTOR");
    }

    @Test
    void validateToken_shouldReturnFalseForInvalidOrTamperedToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-08T08:00:00Z"), ZoneOffset.UTC);
        JwtProperties properties = new JwtProperties();
        properties.setSecret(VALID_SECRET);
        properties.setAccessExpirationMs(900_000L);

        JwtTokenProvider provider = new JwtTokenProvider(properties, clock);
        String validToken = provider.generateAccessToken(1L, "user@cliniccare.vn", List.of("ROLE_PATIENT"));
        String tamperedToken = validToken.substring(0, validToken.length() - 4) + "xxxx";

        assertThat(provider.validateToken("not-a-jwt")).isFalse();
        assertThat(provider.validateToken(tamperedToken)).isFalse();
    }

    @Test
    void validateToken_shouldDetectExpiredAccessToken() {
        Instant issuedTime = Instant.parse("2026-12-08T08:00:00Z");
        JwtProperties properties = new JwtProperties();
        properties.setSecret(VALID_SECRET);
        properties.setAccessExpirationMs(60_000L);

        JwtTokenProvider issuerProvider = new JwtTokenProvider(properties, Clock.fixed(issuedTime, ZoneOffset.UTC));
        String token = issuerProvider.generateAccessToken(1L, "user@cliniccare.vn", List.of("ROLE_PATIENT"));

        Instant afterExpiry = issuedTime.plusSeconds(120);
        JwtTokenProvider verifierProvider = new JwtTokenProvider(properties, Clock.fixed(afterExpiry, ZoneOffset.UTC));

        assertThat(verifierProvider.validateToken(token)).isFalse();
        assertThat(verifierProvider.isTokenExpired(token)).isTrue();
    }
}
