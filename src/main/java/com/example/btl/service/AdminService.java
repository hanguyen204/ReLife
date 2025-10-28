package com.example.btl.service;

import com.example.btl.domain.User;
import com.example.btl.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class AdminService {
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public AdminService(UserRepository userRepository, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public void setLocked(Long userId, boolean locked, User actor) {
        User u = userRepository.findById(userId).orElseThrow();
        u.setLocked(locked);
        userRepository.save(u);
        auditLogService.record(actor, locked ? "LOCK_USER" : "UNLOCK_USER", String.valueOf(userId));
    }
}


