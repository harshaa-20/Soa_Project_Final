package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.exception.BadRequestException;
import com.exception.DuplicateResourceException;
import com.exception.ForbiddenException;
import com.exception.UnauthorizedException;
import com.model.User;
import com.repo.UserRepo;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepo, passwordEncoder, jwtService);
    }

    @Test
    void testSignup_Success() {
        User input = new User();
        input.setUsername("john_doe");
        input.setEmail("john@example.com");
        input.setPassword("password123");

        when(userRepo.existsByUsername("john_doe")).thenReturn(false);
        when(userRepo.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User saved = new User();
        saved.setUserId(10L);
        saved.setUsername("john_doe");
        saved.setEmail("john@example.com");
        saved.setPassword("encodedPassword");
        saved.setRole("USER");
        saved.setStatus("ACTIVE");

        when(userRepo.save(any(User.class))).thenReturn(saved);

        Map<String, Object> result = authService.signup(input);

        assertNotNull(result);
        assertEquals("User registered successfully", result.get("message"));
        assertEquals(10L, result.get("userId"));
        assertEquals("john_doe", result.get("username"));
        assertEquals("USER", result.get("role"));
        assertEquals("ACTIVE", result.get("status"));
        verify(userRepo, times(1)).save(any(User.class));
    }

    @Test
    void testSignup_DuplicateUsername_ThrowsConflict() {
        User input = new User();
        input.setUsername("duplicate_user");
        input.setEmail("dup@example.com");
        input.setPassword("secret");

        when(userRepo.existsByUsername("duplicate_user")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.signup(input));
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void testSignup_DuplicateEmail_ThrowsConflict() {
        User input = new User();
        input.setUsername("unique_user");
        input.setEmail("existing@example.com");
        input.setPassword("secret");

        when(userRepo.existsByUsername("unique_user")).thenReturn(false);
        when(userRepo.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.signup(input));
    }

    @Test
    void testSignup_MissingUsername_ThrowsBadRequest() {
        User input = new User();
        input.setEmail("test@example.com");
        input.setPassword("pass");

        assertThrows(BadRequestException.class, () -> authService.signup(input));
    }

    @Test
    void testLogin_Success() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("active_user");
        user.setPassword("hashedPass");
        user.setStatus("ACTIVE");
        user.setRole("USER");
        user.setEmail("active@example.com");

        when(userRepo.findByUsername("active_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("rawPass", "hashedPass")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("mock.jwt.token");

        Map<String, Object> response = authService.login("active_user", "rawPass");

        assertNotNull(response);
        assertEquals("Login successful", response.get("message"));
        assertEquals("mock.jwt.token", response.get("token"));
        assertEquals(1L, response.get("userId"));
    }

    @Test
    void testLogin_InvalidPassword_ThrowsUnauthorized() {
        User user = new User();
        user.setUsername("active_user");
        user.setPassword("hashedPass");
        user.setStatus("ACTIVE");

        when(userRepo.findByUsername("active_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "hashedPass")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login("active_user", "wrongPass"));
    }

    @Test
    void testLogin_UserNotFound_ThrowsUnauthorized() {
        when(userRepo.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> authService.login("unknown", "pass"));
    }

    @Test
    void testLogin_InactiveAccount_ThrowsForbidden() {
        User user = new User();
        user.setUsername("inactive_user");
        user.setPassword("hashedPass");
        user.setStatus("INACTIVE");

        when(userRepo.findByUsername("inactive_user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass", "hashedPass")).thenReturn(true);

        assertThrows(ForbiddenException.class, () -> authService.login("inactive_user", "pass"));
    }
}
