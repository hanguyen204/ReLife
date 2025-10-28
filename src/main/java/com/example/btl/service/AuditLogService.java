package com.example.btl.service;

import com.example.btl.domain.AuditLog;
import com.example.btl.domain.User;
import com.example.btl.repository.AuditLogRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(User actor, String action, String target) {
        AuditLog log = AuditLog.builder()
                .actor(actor)
                .action(action)
                .target(target)
                .timestamp(Instant.now())
                .build();
        auditLogRepository.save(log);
    }

    public java.util.List<AuditLog> find(Long userId, String action, Instant from, Instant to) {
        Specification<AuditLog> spec = Specification.where(null);
        if (userId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("actor").get("id"), userId));
        }
        if (action != null && !action.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("action"), action));
        }
        if (from != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("timestamp"), from));
        }
        if (to != null) {
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("timestamp"), to));
        }
        return auditLogRepository.findAll(spec, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "timestamp"));
    }
}


