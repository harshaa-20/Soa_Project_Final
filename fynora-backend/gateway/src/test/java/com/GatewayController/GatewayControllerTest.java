package com.GatewayController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.security.JwtValidatorService;
import com.service.Gatewayservice;

@ExtendWith(MockitoExtension.class)
public class GatewayControllerTest {

    @Mock
    private Gatewayservice gatewayService;

    @Mock
    private JwtValidatorService jwtValidatorService;

    @InjectMocks
    private gatewaycontroller gatewayController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(gatewayController).build();
    }

    @Test
    void testPublicEndpoint_Signup_PermittedWithoutToken() throws Exception {
        ResponseEntity<?> dummyResp = ResponseEntity.status(HttpStatus.CREATED).body("{\"status\":\"User registered\"}");
        doReturn(dummyResp).when(gatewayService).invokePostService(eq("authenticationservice"), eq("auth/signup"), anyString());

        mockMvc.perform(post("/gateway/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test\",\"password\":\"pass\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void testProtectedEndpoint_MissingToken_Returns401() throws Exception {
        mockMvc.perform(get("/gateway/categories"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void testProtectedEndpoint_InvalidToken_Returns401() throws Exception {
        when(jwtValidatorService.isTokenValid("bad-token")).thenReturn(false);

        mockMvc.perform(get("/gateway/categories")
                .header("Authorization", "Bearer bad-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Token is invalid or expired"));
    }

    @Test
    void testAdminEndpoint_UserRole_Returns403Forbidden() throws Exception {
        when(jwtValidatorService.isTokenValid("valid-user-token")).thenReturn(true);
        when(jwtValidatorService.extractRole("valid-user-token")).thenReturn("USER");

        mockMvc.perform(post("/gateway/categories")
                .header("Authorization", "Bearer valid-user-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Executive Travel\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied: ADMIN role required"));
    }

    @Test
    void testAdminEndpoint_AdminRole_Success() throws Exception {
        when(jwtValidatorService.isTokenValid("valid-admin-token")).thenReturn(true);
        when(jwtValidatorService.extractRole("valid-admin-token")).thenReturn("ADMIN");

        ResponseEntity<?> dummyResp = ResponseEntity.status(HttpStatus.CREATED).body("{\"status\":\"Category Added Successfully\"}");
        doReturn(dummyResp).when(gatewayService).invokePostServiceWithToken(eq("categoryservice"), eq("categories"), anyString(), eq("Bearer valid-admin-token"));

        mockMvc.perform(post("/gateway/categories")
                .header("Authorization", "Bearer valid-admin-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Executive Travel\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void testProtectedExpenses_ValidUserToken_Success() throws Exception {
        when(jwtValidatorService.isTokenValid("user-token")).thenReturn(true);

        ResponseEntity<?> dummyResp = ResponseEntity.ok("{\"status\":\"Success\"}");
        doReturn(dummyResp).when(gatewayService).invokeServiceWithToken(eq("expenseservice"), eq("expenses/user/1"), eq("Bearer user-token"));

        mockMvc.perform(get("/gateway/expenses/user/1")
                .header("Authorization", "Bearer user-token"))
                .andExpect(status().isOk());
    }
}
