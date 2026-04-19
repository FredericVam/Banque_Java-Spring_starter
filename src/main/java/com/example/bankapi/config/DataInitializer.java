package com.example.bankapi.config;

import com.example.bankapi.entity.Role;
import com.example.bankapi.entity.User;
import com.example.bankapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository) {
        return args -> {
            if (!userRepository.existsByEmail("admin@bank.local")) {
                userRepository.save(User.builder()
                        .email("admin@bank.local")
                        .password(passwordEncoder.encode("Admin1234!"))
                        .role(Role.ROLE_ADMIN)
                        .build());
            }
        };
    }
}
