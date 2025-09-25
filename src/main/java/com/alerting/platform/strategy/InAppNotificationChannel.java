// InAppNotificationChannel.java
package com.alerting.platform.strategy;

import com.alerting.platform.entity.Alert;
import com.alerting.platform.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InAppNotificationChannel implements NotificationChannel {

    @Override
    public boolean sendNotification(Alert alert, User user) {
        log.info("Sending in-app notification to user: {} for alert: {}", user.getUsername(), alert.getTitle());
        // Simulate in-app notification logic
        // In real implementation, this would push to websocket/SSE/messaging queue
        return true;
    }

    @Override
    public String getChannelType() {
        return "IN_APP";
    }
}