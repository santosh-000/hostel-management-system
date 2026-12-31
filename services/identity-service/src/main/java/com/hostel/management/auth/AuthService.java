package com.hostel.management.auth;

import com.hostel.management.auth.dto.AuthResponse;
import com.hostel.management.auth.dto.LoginRequest;
import com.hostel.management.auth.dto.RegisterRequest;
import com.hostel.management.auth.dto.UserResponse;
import com.hostel.management.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserAccountRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        UserAccount user = users.save(new UserAccount(
                request.name().trim(),
                email,
                request.phone() == null ? null : request.phone().trim(),
                passwordEncoder.encode(request.password()),
                UserRole.USER));
        return new AuthResponse(true, "Registration successful", UserResponse.from(user), null);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserAccount user = users.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .filter(account -> passwordEncoder.matches(request.password(), account.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(
                true,
                "Login successful",
                UserResponse.from(user),
                jwtService.issueToken(user.getEmail(), user.getRole().name(), user.getName()));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
