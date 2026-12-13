package com.Content_Publishing_Workflow_API.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-jwt-secret-key-with-sufficient-length-1234";

    @Test
    void generatesAndValidatesTokenForMatchingUser() {
        JwtService jwtService = new JwtService(SECRET, 60_000L);
        UserDetails user = User.withUsername("asha@example.com")
            .password("encoded")
            .roles("AUTHOR")
            .build();

        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("asha@example.com");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }

    @Test
    void rejectsExpiredToken() {
        JwtService jwtService = new JwtService(SECRET, -1_000L);
        UserDetails user = User.withUsername("asha@example.com")
            .password("encoded")
            .roles("AUTHOR")
            .build();

        String expiredToken = jwtService.generateToken(user);

        assertThat(jwtService.isTokenValid(expiredToken, user)).isFalse();
    }

    @Test
    void rejectsTamperedTokenAndDifferentUser() {
        JwtService jwtService = new JwtService(SECRET, 60_000L);
        UserDetails asha = User.withUsername("asha@example.com")
            .password("encoded")
            .roles("AUTHOR")
            .build();
        UserDetails other = User.withUsername("other@example.com")
            .password("encoded")
            .roles("AUTHOR")
            .build();

        String token = jwtService.generateToken(asha);

        assertThat(jwtService.isTokenValid(token, other)).isFalse();
        assertThat(jwtService.isTokenValid(token + "tamper", asha)).isFalse();
    }

    @Test
    void rejectsShortSecretOnConstruction() {
        assertThatThrownBy(() -> new JwtService("too-short", 60_000L))
            .isInstanceOf(IllegalStateException.class);
    }
}
