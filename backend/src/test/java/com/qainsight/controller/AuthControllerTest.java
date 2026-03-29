package com.qainsight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qainsight.dto.request.LoginRequest;
import com.qainsight.dto.request.RegisterRequest;
import com.qainsight.dto.response.AuthResponse;
import com.qainsight.security.JwtAuthFilter;
import com.qainsight.security.JwtTokenProvider;
import com.qainsight.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoBean private AuthService authService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    @Test
    void register_shouldReturn200() throws Exception {
        AuthResponse response = AuthResponse.builder()
            .token("jwt-token")
            .tenantId("t1")
            .email("test@example.com")
            .fullName("Test")
            .role("ADMIN")
            .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        RegisterRequest request = new RegisterRequest();
        request.setTenantName("Org");
        request.setFullName("Test");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        mockMvc.perform(post("/api/v1/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("jwt-token"))
            .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void login_shouldReturn200() throws Exception {
        AuthResponse response = AuthResponse.builder()
            .token("jwt-token")
            .tenantId("t1")
            .email("test@example.com")
            .fullName("Test")
            .role("ADMIN")
            .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        LoginRequest request = new LoginRequest("t1", "test@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("jwt-token"));
    }
}
