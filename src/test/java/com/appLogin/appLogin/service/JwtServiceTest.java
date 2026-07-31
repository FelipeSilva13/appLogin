package com.appLogin.appLogin.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void shouldGenerateAndValidateToken() {
        JwtService jwtService = new JwtService("test-secret-for-jwt-should-be-long-enough-123456", 3_600_000L);

        String token = jwtService.generateToken("usuario@email.com");

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractSubject(token)).isEqualTo("usuario@email.com");
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtService jwtService = new JwtService("test-secret-for-jwt-should-be-long-enough-123456", -1L);

        String token = jwtService.generateToken("usuario@email.com");

        assertThat(jwtService.isTokenValid(token)).isFalse();
    }
}
