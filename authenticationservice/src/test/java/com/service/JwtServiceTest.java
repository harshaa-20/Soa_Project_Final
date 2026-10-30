package com.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.model.User;

class JwtServiceTest {
    private static final String SECRET = "FynoraUnitTestSecretKeyMustBeAtLeast32Chars";
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 60_000);
    }

    @Test
    void generatesAndValidatesTokenForUser() {
        User user = new User();
        user.setUserId(7L);
        user.setUsername("testuser");
        user.setRole("USER");

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("testuser", jwtService.extractUsername(token));
    }

    @Test
    void rejectsTamperedToken() {
        User user = new User();
        user.setUserId(7L);
        user.setUsername("testuser");
        user.setRole("USER");
        String token = jwtService.generateToken(user);
        String tampered = token.substring(0, token.length() - 2) + "aa";

        assertFalse(jwtService.isTokenValid(tampered));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService expiredJwtService = new JwtService(SECRET, -1);
        User user = new User();
        user.setUserId(7L);
        user.setUsername("testuser");
        user.setRole("USER");

        assertFalse(expiredJwtService.isTokenValid(expiredJwtService.generateToken(user)));
    }
}
