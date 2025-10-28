package com.example.btl.controller;

import com.example.btl.domain.User;
import com.example.btl.service.AdminService;
import com.example.btl.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;
    private final com.example.btl.repository.UserRepository userRepository;

    public AdminController(AdminService adminService, com.example.btl.repository.UserRepository userRepository) {
        this.adminService = adminService;
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> users() {
        return ResponseEntity.ok(adminService.listUsers());
    }

    @PostMapping("/users/{id}/lock")
    public ResponseEntity<Void> lock(@PathVariable Long id) {
        User actor = currentUser();
        adminService.setLocked(id, true, actor);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/users/{id}/unlock")
    public ResponseEntity<Void> unlock(@PathVariable Long id) {
        User actor = currentUser();
        adminService.setLocked(id, false, actor);
        return ResponseEntity.ok().build();
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(auth.getName()).orElseThrow();
    }
}


