// AnalyticsDto.java
package com.alerting.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

public class AnalyticsDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SystemMetrics {
        private Long totalAlertsCreated;
        private Long totalNotificationsDelivered;
        private Long totalNotificationsSent;
        private Double deliveryRate;
        private Map<String, Long> alertsBySeverity;
        private Map<String, Long> alertsByStatus;
        private Long totalSnoozedAlerts;
        private Long totalReadAlerts;
        private Long totalUnreadAlerts;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertMetrics {
        private Long alertId;
        private String alertTitle;
        private Long totalDeliveries;
        private Long readCount;
        private Long unreadCount;
        private Long snoozedCount;
        private Double engagementRate;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserMetrics {
        private Long userId;
        private String username;
        private Long totalAlertsReceived;
        private Long readCount;
        private Long snoozedCount;
        private Double responseRate;
    }
}