package com.security;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtValidatorServiceTest {

    private JwtValidatorService jwtValidatorService;
    private final String secret = "SpendWiseFinancialAnalyticsSecretKey2026ForJWTAuthentication";
    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        jwtValidatorService = new JwtValidatorService(secret);
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void testValidToken_ValidationSucceeds() {
        String token = Jwts.builder()
                .subject("alice")
                .claim("userId", 5L)
                .claim("role", "ADMIN")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 600000))
                .signWith(secretKey)
                .compact();

        assertTrue(jwtValidatorService.isTokenValid(token));
        assertEquals("alice", jwtValidatorService.extractUsername(token));
        assertEquals("ADMIN", jwtValidatorService.extractRole(token));
        assertEquals(5L, jwtValidatorService.extractUserId(token));
    }

    @Test
    void testInvalidToken_ReturnsFalse() {
        assertFalse(jwtValidatorService.isTokenValid("bad.token.here"));
        assertFalse(jwtValidatorService.isTokenValid(null));
        assertFalse(jwtValidatorService.isTokenValid(""));
    }

    @Test
    void testExpiredToken_ReturnsFalse() {
        String expiredToken = Jwts.builder()
                .subject("bob")
                .issuedAt(new Date(System.currentTimeMillis() - 200000))
                .expiration(new Date(System.currentTimeMillis() - 100000))
                .signWith(secretKey)
                .compact();

        assertFalse(jwtValidatorService.isTokenValid(expiredToken));
    }
}
