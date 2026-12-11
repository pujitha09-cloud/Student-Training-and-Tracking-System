package com.example.demo.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.demo.Entity.UserEntity;
import com.example.demo.repo.User;

@Configuration
public class AdminInitializer {
    @Bean
    CommandLineRunner createAdmin(User users, PasswordEncoder encoder,
            @Value("${app.admin.email:admin@gmail.com}") String email,
            @Value("${app.admin.password:ChangeMe123!}") String password) {
        return args -> {
            if (users.findByEmail(email).isEmpty()) {
                UserEntity admin = new UserEntity();
                admin.setEmail(email);
                admin.setPassword(encoder.encode(password));
                admin.setRole("ADMIN");
                users.save(admin);
                System.out.println("Initial admin account created for " + email + ". Change the configured password before deployment.");
            }
        };
    }
}
