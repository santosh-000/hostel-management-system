package com.hostel.management.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminAccountSeeder implements ApplicationRunner {
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String name;

    public AdminAccountSeeder(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password,
            @Value("${app.admin.name:Hostel Administrator}") String name) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            return;
        }
        if (email.isBlank() || password.length() < 8) {
            throw new IllegalStateException(
                    "Configure both APP_ADMIN_EMAIL and an APP_ADMIN_PASSWORD of at least 8 characters");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!users.existsByEmailIgnoreCase(normalizedEmail)) {
            users.save(new UserAccount(
                    name.trim(),
                    normalizedEmail,
                    null,
                    passwordEncoder.encode(password),
                    UserRole.ADMIN));
        }
    }
}
