package com.antigravity.scriptcast.service.notification;

import com.antigravity.scriptcast.domain.enums.NotificationEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    private static final Map<NotificationEventType, String> SUBJECT_MAP = Map.ofEntries(
        Map.entry(NotificationEventType.APPLICATION_RECEIVED,     "Your application has been received"),
        Map.entry(NotificationEventType.APPLICATION_SHORTLISTED,  "Great news — you've been shortlisted!"),
        Map.entry(NotificationEventType.APPLICATION_REJECTED,     "Update on your application"),
        Map.entry(NotificationEventType.AUDITION_SCHEDULED,       "Your audition has been scheduled"),
        Map.entry(NotificationEventType.AUDITION_RESULT_RECORDED, "Audition result update"),
        Map.entry(NotificationEventType.ROLE_PUBLISHED,           "A new role is now open"),
        Map.entry(NotificationEventType.ROLE_FILLED,              "Role casting is complete"),
        Map.entry(NotificationEventType.SCRIPT_UPDATED,           "A script you follow has been updated"),
        Map.entry(NotificationEventType.FEEDBACK_PUBLISHED,       "Your audition feedback is ready"),
        Map.entry(NotificationEventType.USER_SUSPENDED,           "Your account status has changed")
    );

    @Async
    public void sendNotificationEmail(String toEmail, String recipientName,
                                      NotificationEventType eventType, Map<String, Object> payload) {
        try {
            String subject = SUBJECT_MAP.getOrDefault(eventType, "ScriptCast notification");
            String body = buildBody(recipientName, eventType, payload);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("[ScriptCast] " + subject);
            message.setText(body);
            message.setFrom("noreply@scriptcast.io");

            mailSender.send(message);
            log.info("Email sent to {} for event {}", toEmail, eventType);
        } catch (Exception e) {
            log.error("Failed to send email to {} for event {}: {}", toEmail, eventType, e.getMessage());
            throw e;   // Caller sets FAILED status
        }
    }

    @Async
    public void sendVerificationEmail(String toEmail, String name, String verificationToken,
                                      String frontendUrl) {
        try {
            String link = frontendUrl + "/auth/verify?token=" + verificationToken;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("[ScriptCast] Verify your email address");
            message.setText(String.format("""
                    Hi %s,

                    Welcome to ScriptCast! Please verify your email address by clicking the link below:

                    %s

                    This link expires in 24 hours.

                    If you didn't create an account, you can safely ignore this email.

                    — The ScriptCast Team
                    """, name, link));
            message.setFrom("noreply@scriptcast.io");
            mailSender.send(message);
            log.info("Verification email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send verification email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String name, String resetLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("[ScriptCast] Reset your password");
            message.setText(String.format("""
                    Hi %s,

                    We received a request to reset your ScriptCast password.
                    Click the link below to set a new password (valid for 1 hour):

                    %s

                    If you didn't request this, you can safely ignore this email.

                    — The ScriptCast Team
                    """, name, resetLink));
            message.setFrom("noreply@scriptcast.io");
            mailSender.send(message);
            log.info("Password reset email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
        }
    }

    private String buildBody(String name, NotificationEventType eventType, Map<String, Object> payload) {
        return String.format("""
                Hi %s,

                %s

                %s

                Log in to ScriptCast to view more details.

                — The ScriptCast Team
                """,
                name,
                SUBJECT_MAP.getOrDefault(eventType, "You have a new notification."),
                payload.isEmpty() ? "" : "Details: " + payload
        );
    }
}
