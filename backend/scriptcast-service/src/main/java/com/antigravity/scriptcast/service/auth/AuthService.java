package com.antigravity.scriptcast.service.auth;

import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.AccountStatus;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.domain.enums.UserRole;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.auth.dto.AuthResponse;
import com.antigravity.scriptcast.service.auth.dto.LoginRequest;
import com.antigravity.scriptcast.service.auth.dto.RegisterRequest;
import com.antigravity.scriptcast.service.notification.EmailService;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final EmailService emailService;

    @Value("${scriptcast.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered: " + request.email());
        }

        String verificationToken = UUID.randomUUID().toString();
        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                request.name(),
                request.role()
        );
        user.setEmailVerificationToken(verificationToken);
        User saved = userRepository.save(user);

        // Send verification email asynchronously — runs in separate thread so tx commits first
        emailService.sendVerificationEmail(saved.getEmail(), saved.getName(), verificationToken, frontendUrl);

        auditService.logAuth(saved.getId(), AuditAction.AUTH_REGISTER, "User registered with role: " + request.role());
        log.info("User registered: {} with role {}", request.email(), request.role());
        return saved;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new BadCredentialsException("Account is not active. Status: " + user.getStatus());
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        auditService.logAuth(user.getId(), AuditAction.AUTH_LOGIN, "Login successful");
        return new AuthResponse(accessToken, refreshToken, user.getId(), user.getRole(), user.getName());
    }

    @Transactional
    public void verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or expired verification token"));
        user.setStatus(AccountStatus.ACTIVE);
        user.setEmailVerificationToken(null);
        userRepository.save(user);
        auditService.logAuth(user.getId(), AuditAction.AUTH_VERIFY_EMAIL, "Email verified");
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        String hash = hashToken(refreshToken);
        User user = userRepository.findByRefreshTokenHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        // Rotation: invalidate old token
        user.setRefreshTokenHash(null);
        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);
        userRepository.save(user);

        return new AuthResponse(newAccessToken, newRefreshToken, user.getId(), user.getRole(), user.getName());
    }

    @Transactional
    public void logout(UUID userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setRefreshTokenHash(null);
            userRepository.save(user);
            auditService.logAuth(userId, AuditAction.AUTH_LOGOUT, "User logged out");
        });
    }

    public String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash token", e);
        }
    }
}
