package com.example.btl.config;

import com.example.btl.domain.Role;
import com.example.btl.domain.User;
import com.example.btl.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String adminEmail = "admin@example.com";
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = User.builder()
                        .email(adminEmail)
                        .passwordHash(passwordEncoder.encode("Admin@123"))
                        .fullName("Administrator")
                        .roles(Set.of(Role.ROLE_ADMIN))
                        .locked(false)
                        .build();
                userRepository.save(admin);
            }
        };
    }
}


