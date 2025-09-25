// UserSubscriptionObserver.java
package com.alerting.platform.observer;

import com.alerting.platform.entity.Alert;
import com.alerting.platform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserSubscriptionObserver implements AlertObserver {

    private final NotificationService notificationService;

    @Override
    public void update(Alert alert, String eventType) {
        log.info("Alert event received: {} for alert: {}", eventType, alert.getTitle());

        switch (eventType) {
            case "CREATED":
                notificationService.deliverAlertToTargetUsers(alert);
                break;
            case "UPDATED":
                notificationService.handleAlertUpdate(alert);
                break;
            case "EXPIRED":
                log.info("Alert expired: {}", alert.getTitle());
                break;
            default:
                log.warn("Unknown event type: {}", eventType);
        }
    }
}
