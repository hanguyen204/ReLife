package com.example.btl.service;

import com.example.btl.domain.User;
import com.example.btl.dto.UserDtos;
import com.example.btl.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public UserDtos.ProfileResponse getMyProfile() {
        User me = getCurrentUser();
        UserDtos.ProfileResponse resp = new UserDtos.ProfileResponse();
        resp.setId(me.getId());
        resp.setEmail(me.getEmail());
        resp.setFullName(me.getFullName());
        resp.setLocked(me.isLocked());
        return resp;
    }

    @Transactional
    public UserDtos.ProfileResponse updateMyProfile(UserDtos.UpdateProfileRequest request) {
        User me = getCurrentUser();
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            me.setFullName(request.getFullName());
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            me.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        }
        userRepository.save(me);
        auditLogService.record(me, "UPDATE_PROFILE", String.valueOf(me.getId()));
        return getMyProfile();
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email).orElseThrow();
    }
}


