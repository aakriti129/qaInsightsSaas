package com.qainsight.service;

import com.qainsight.domain.enums.PlanType;
import com.qainsight.domain.enums.Role;
import com.qainsight.domain.model.Tenant;
import com.qainsight.domain.model.User;
import com.qainsight.dto.request.LoginRequest;
import com.qainsight.dto.request.RegisterRequest;
import com.qainsight.dto.response.AuthResponse;
import com.qainsight.exception.UnauthorizedException;
import com.qainsight.repository.UserRepository;
import com.qainsight.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private TenantService tenantService;
    @Mock private JwtTokenProvider tokenProvider;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private Tenant tenant;
    private User user;

    @BeforeEach
    void setUp() {
        tenant = Tenant.builder()
            .id("t1")
            .tenantId("tenant-123")
            .name("Test Org")
            .planType(PlanType.FREE)
            .build();

        user = User.builder()
            .id("u1")
            .tenantId("tenant-123")
            .email("test@example.com")
            .password("encodedPassword")
            .fullName("Test User")
            .role(Role.ADMIN)
            .build();

        registerRequest = new RegisterRequest();
        registerRequest.setTenantName("Test Org");
        registerRequest.setFullName("Test User");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setPlanType(PlanType.FREE);
        registerRequest.setRole(Role.ADMIN);

        loginRequest = new LoginRequest("tenant-123", "test@example.com", "password123");
    }

    @Test
    void register_shouldCreateTenantAndUser() {
        when(tenantService.createTenant("Test Org", PlanType.FREE)).thenReturn(tenant);
        when(userRepository.existsByTenantIdAndEmail("tenant-123", "test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(tokenProvider.generateToken("u1", "test@example.com", "tenant-123", "ADMIN"))
            .thenReturn("jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getTenantId()).isEqualTo("tenant-123");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void login_shouldReturnToken() {
        when(userRepository.findByTenantIdAndEmail("tenant-123", "test@example.com"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(tokenProvider.generateToken("u1", "test@example.com", "tenant-123", "ADMIN"))
            .thenReturn("jwt-token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void login_withInvalidPassword_shouldThrowUnauthorized() {
        when(userRepository.findByTenantIdAndEmail("tenant-123", "test@example.com"))
            .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
            .isInstanceOf(UnauthorizedException.class)
            .hasMessage("Invalid credentials");
    }

    @Test
    void login_withUnknownUser_shouldThrowUnauthorized() {
        when(userRepository.findByTenantIdAndEmail("tenant-123", "test@example.com"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
            .isInstanceOf(UnauthorizedException.class);
    }
}
