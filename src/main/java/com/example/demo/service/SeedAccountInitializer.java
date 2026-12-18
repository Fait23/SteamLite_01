package com.example.demo.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SeedAccountInitializer implements ApplicationRunner {
    private static final String PLACEHOLDER_PASSWORD_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public SeedAccountInitializer(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        String userPasswordHash = passwordEncoder.encode("User123!");
        jdbcTemplate.update("UPDATE users SET password_hash = ? WHERE email = ? AND password_hash = ?",
                userPasswordHash, "daniar@alatoo.edu.kg", PLACEHOLDER_PASSWORD_HASH);
        jdbcTemplate.update("UPDATE users SET password_hash = ? WHERE email = ? AND password_hash = ?",
                userPasswordHash, "alex@example.com", PLACEHOLDER_PASSWORD_HASH);

        jdbcTemplate.update("UPDATE users SET password_hash = ? WHERE email = ? AND password_hash = ?",
                passwordEncoder.encode("Admin123!"), "admin@steamlite.com", PLACEHOLDER_PASSWORD_HASH);
    }
}