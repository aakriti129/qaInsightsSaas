package com.qainsight.service;

import com.qainsight.domain.model.Tenant;
import com.qainsight.domain.model.User;
import com.qainsight.dto.request.LoginRequest;
import com.qainsight.dto.request.RegisterRequest;
import com.qainsight.dto.response.AuthResponse;
import com.qainsight.exception.UnauthorizedException;
import com.qainsight.repository.UserRepository;
import com.qainsight.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TenantService tenantService;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse register(RegisterRequest request) {
        Tenant tenant = tenantService.createTenant(request.getTenantName(), request.getPlanType());

        if (userRepository.existsByTenantIdAndEmail(tenant.getTenantId(), request.getEmail())) {
            throw new IllegalArgumentException("Email already registered for this tenant");
        }

        User user = User.builder()
            .tenantId(tenant.getTenantId())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .fullName(request.getFullName())
            .role(request.getRole())
            .build();

        user = userRepository.save(user);
        log.info("User registered: {} for tenant: {}", user.getEmail(), tenant.getTenantId());

        String token = tokenProvider.generateToken(
            user.getId(), user.getEmail(), user.getTenantId(), user.getRole().name());

        return AuthResponse.builder()
            .token(token)
            .tenantId(tenant.getTenantId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole().name())
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByTenantIdAndEmail(request.getTenantId(), request.getEmail())
            .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        String token = tokenProvider.generateToken(
            user.getId(), user.getEmail(), user.getTenantId(), user.getRole().name());

        log.info("User logged in: {} for tenant: {}", user.getEmail(), user.getTenantId());

        return AuthResponse.builder()
            .token(token)
            .tenantId(user.getTenantId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole().name())
            .build();
    }
}
