package com.antigravity.scriptcast.notification;

import com.antigravity.scriptcast.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationRetryScheduler {

    private final NotificationService notificationService;

    /**
     * Every 15 minutes, retry any notifications where the email delivery failed.
     */
    @Scheduled(fixedDelayString = "PT15M")
    public void retryFailedEmails() {
        log.debug("Running failed email retry job");
        notificationService.retryFailedEmails();
    }
}
