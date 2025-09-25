// EmailNotificationChannel.java (Future scope)
package com.alerting.platform.strategy;

import com.alerting.platform.entity.Alert;
import com.alerting.platform.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmailNotificationChannel implements NotificationChannel {

    @Override
    public boolean sendNotification(Alert alert, User user) {
        log.info("Sending email notification to: {} for alert: {}", user.getEmail(), alert.getTitle());
        // Future implementation: integrate with email service
        return true;
    }

    @Override
    public String getChannelType() {
        return "EMAIL";
    }
}
