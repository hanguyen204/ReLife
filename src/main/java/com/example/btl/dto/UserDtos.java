package com.example.btl.dto;

import lombok.Data;

public class UserDtos {
    @Data
    public static class ProfileResponse {
        private Long id;
        private String email;
        private String fullName;
        private boolean locked;
    }

    @Data
    public static class UpdateProfileRequest {
        private String fullName;
        private String newPassword; 
    }
}


