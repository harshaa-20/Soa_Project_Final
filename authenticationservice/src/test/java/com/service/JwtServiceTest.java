package com.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Claims;

import com.model.User;

public class JwtServiceTest {

    private JwtService jwtService;
    private final String secret = "SpendWiseFinancialAnalyticsSecretKey2026ForJWTAuthentication";
    private final long expiration = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(secret, expiration);
    }

    @Test
    void testGenerateAndValidateToken_Success() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        user.setRole("USER");

        String token = jwtService.generateToken(user);
        assertNotNull(token);
        assertTrue(token.length() > 20);

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("testuser", jwtService.extractUsername(token));

        Claims claims = jwtService.extractClaims(token);
        assertEquals(1L, ((Number) claims.get("userId")).longValue());
        assertEquals("USER", claims.get("role"));
    }

    @Test
    void testTokenValidity_InvalidToken_ReturnsFalse() {
        assertFalse(jwtService.isTokenValid("invalid.jwt.token"));
        assertFalse(jwtService.isTokenValid(""));
        assertFalse(jwtService.isTokenValid(null));
    }

    @Test
    void testTokenValidity_ExpiredToken_ReturnsFalse() {
        // JwtService with negative expiration (already expired)
        JwtService expiredJwtService = new JwtService(secret, -1000);
        User user = new User();
        user.setUserId(2L);
        user.setUsername("expireduser");
        user.setRole("USER");

        String token = expiredJwtService.generateToken(user);
        assertFalse(expiredJwtService.isTokenValid(token));
    }
}
