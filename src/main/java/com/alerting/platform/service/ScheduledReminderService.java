// ScheduledReminderService.java
package com.alerting.platform.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledReminderService {

    private final NotificationService notificationService;

    // Run every 2 hours to send reminders
    @Scheduled(fixedRate = 2 * 60 * 60 * 1000) // 2 hours in milliseconds
    public void sendScheduledReminders() {
        log.info("Starting scheduled reminder process...");
        try {
            notificationService.sendReminders();
            log.info("Completed scheduled reminder process");
        } catch (Exception e) {
            log.error("Error during scheduled reminder process", e);
        }
    }

    // Run every hour to process expired snoozes
    @Scheduled(fixedRate = 60 * 60 * 1000) // 1 hour in milliseconds
    public void processExpiredSnoozes() {
        log.info("Starting expired snooze processing...");
        try {
            notificationService.processExpiredSnoozes();
            log.info("Completed expired snooze processing");
        } catch (Exception e) {
            log.error("Error during expired snooze processing", e);
        }
    }

    // Manual trigger for testing purposes
    public void triggerRemindersManually() {
        log.info("Manual reminder trigger initiated...");
        notificationService.sendReminders();
    }

    public void triggerExpiredSnoozesManually() {
        log.info("Manual expired snooze processing initiated...");
        notificationService.processExpiredSnoozes();
    }
}