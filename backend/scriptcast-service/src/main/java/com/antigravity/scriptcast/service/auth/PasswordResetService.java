package com.antigravity.scriptcast.service.auth;

import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.notification.EmailService;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

/**
 * Handles the password reset flow:
 * 1. request()  → generate UUID token, store in Redis (1hr TTL), send email.
 * 2. confirm()  → validate token from Redis, hash+store new password, delete token.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final String REDIS_PREFIX = "pwd-reset:";
    private static final Duration TOKEN_TTL = Duration.ofHours(1);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;
    private final EmailService emailService;
    private final AuditService auditService;

    @Value("${scriptcast.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Transactional(readOnly = true)
    public void requestReset(String email) {
        // Always return success (don't reveal whether email exists)
        userRepository.findByEmail(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            redisTemplate.opsForValue().set(REDIS_PREFIX + token, user.getId().toString(), TOKEN_TTL);

            String resetLink = frontendUrl + "/auth/reset-password?token=" + token;
            emailService.sendPasswordResetEmail(email, user.getName(), resetLink);
            log.info("Password reset requested for user {}", user.getId());
        });
    }

    @Transactional
    public void confirmReset(String token, String newPassword) {
        String redisKey = REDIS_PREFIX + token;
        String userIdStr = redisTemplate.opsForValue().get(redisKey);

        if (userIdStr == null) {
            throw new IllegalArgumentException("Invalid or expired password reset token.");
        }

        UUID userId = UUID.fromString(userIdStr);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        // Invalidate any refresh token so all sessions are forced to re-login
        user.setRefreshTokenHash(null);
        userRepository.save(user);

        // Burn the token
        redisTemplate.delete(redisKey);

        auditService.logAuth(userId, AuditAction.AUTH_PASSWORD_RESET, "Password reset confirmed");
        log.info("Password reset completed for user {}", userId);
    }
}
