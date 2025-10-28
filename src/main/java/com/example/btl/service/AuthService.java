package com.example.btl.service;

import com.example.btl.domain.RefreshToken;
import com.example.btl.domain.Role;
import com.example.btl.domain.User;
import com.example.btl.dto.AuthDtos;
import com.example.btl.repository.RefreshTokenRepository;
import com.example.btl.repository.UserRepository;
import com.example.btl.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public void register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .roles(Set.of(Role.ROLE_USER))
                .build();
        userRepository.save(user);
    }

    @Transactional
    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", user.getRoles());
        String accessToken = jwtService.generateToken(user.getEmail(), claims);
        RefreshToken refreshToken = issueRefreshToken(user);
        AuthDtos.TokenResponse resp = new AuthDtos.TokenResponse();
        resp.setAccessToken(accessToken);
        resp.setRefreshToken(refreshToken.getToken());
        resp.setExpiresIn(900);
        resp.setRoles(user.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()));
        auditLogService.record(user, "LOGIN", null);
        return resp;
    }

    @Transactional
    public AuthDtos.TokenResponse refresh(String refreshTokenStr) {
        RefreshToken rt = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token expired or revoked");
        }
        User user = rt.getUser();
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", user.getRoles());
        String newAccess = jwtService.generateToken(user.getEmail(), claims);
        AuthDtos.TokenResponse resp = new AuthDtos.TokenResponse();
        resp.setAccessToken(newAccess);
        resp.setRefreshToken(rt.getToken());
        resp.setExpiresIn(900);
        resp.setRoles(user.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()));
        auditLogService.record(user, "REFRESH", null);
        return resp;
    }

    private RefreshToken issueRefreshToken(User user) {
        RefreshToken token = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plusSeconds(7 * 24 * 3600))
                .revoked(false)
                .build();
        return refreshTokenRepository.save(token);
    }
}


