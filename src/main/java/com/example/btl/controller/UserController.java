package com.example.btl.controller;

import com.example.btl.dto.UserDtos;
import com.example.btl.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<UserDtos.ProfileResponse> me() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    @PutMapping
    public ResponseEntity<UserDtos.ProfileResponse> update(@Valid @RequestBody UserDtos.UpdateProfileRequest req) {
        return ResponseEntity.ok(userService.updateMyProfile(req));
    }
}


