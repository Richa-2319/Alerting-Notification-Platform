// Strategy Pattern - NotificationChannel.java
package com.alerting.platform.strategy;

import com.alerting.platform.entity.Alert;
import com.alerting.platform.entity.User;

public interface NotificationChannel {
    boolean sendNotification(Alert alert, User user);
    String getChannelType();
}