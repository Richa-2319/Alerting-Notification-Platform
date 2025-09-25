// AnalyticsService.java - FINAL CORRECTED VERSION
package com.alerting.platform.service;

import com.alerting.platform.dto.AnalyticsDto;
import com.alerting.platform.enums.PreferenceState;
import com.alerting.platform.enums.Severity;
import com.alerting.platform.enums.AlertStatus;
import com.alerting.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final AlertRepository alertRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final UserAlertPreferenceRepository preferenceRepository;

    public AnalyticsDto.SystemMetrics getSystemMetrics() {
        AnalyticsDto.SystemMetrics metrics = new AnalyticsDto.SystemMetrics();

        // Basic counts
        metrics.setTotalAlertsCreated(alertRepository.count());
        metrics.setTotalNotificationsSent(deliveryRepository.countTotalNotifications());
        metrics.setTotalNotificationsDelivered(deliveryRepository.countDeliveredNotifications());

        // Calculate delivery rate
        Long totalSent = metrics.getTotalNotificationsSent();
        Long totalDelivered = metrics.getTotalNotificationsDelivered();
        if (totalSent > 0) {
            metrics.setDeliveryRate((double) totalDelivered / totalSent * 100);
        } else {
            metrics.setDeliveryRate(0.0);
        }

        // Alerts by severity
        Map<String, Long> alertsBySeverity = new HashMap<>();
        for (Severity severity : Severity.values()) {
            alertsBySeverity.put(severity.name(), alertRepository.countBySeverity(severity));
        }
        metrics.setAlertsBySeverity(alertsBySeverity);

        // Alerts by status
        Map<String, Long> alertsByStatus = new HashMap<>();
        for (AlertStatus status : AlertStatus.values()) {
            alertsByStatus.put(status.name(), (long) alertRepository.findByStatus(status).size());
        }
        metrics.setAlertsByStatus(alertsByStatus);

        // Preference state counts - FIXED: Cast to long and use correct enum case
        metrics.setTotalReadAlerts((long) preferenceRepository.findByState(PreferenceState.READ).size());
        metrics.setTotalUnreadAlerts((long) preferenceRepository.findByState(PreferenceState.UNREAD).size());
        metrics.setTotalSnoozedAlerts((long) preferenceRepository.findByState(PreferenceState.SNOOZED).size());

        return metrics;
    }

    public AnalyticsDto.AlertMetrics getAlertMetrics(Long alertId) {
        AnalyticsDto.AlertMetrics metrics = new AnalyticsDto.AlertMetrics();

        metrics.setAlertId(alertId);

        // Get alert details
        alertRepository.findById(alertId).ifPresent(alert -> {
            metrics.setAlertTitle(alert.getTitle());
        });

        // Count preferences by state - FIXED: Use correct enum case
        Long readCount = preferenceRepository.countByAlertIdAndState(alertId, PreferenceState.READ);
        Long unreadCount = preferenceRepository.countByAlertIdAndState(alertId, PreferenceState.UNREAD);
        Long snoozedCount = preferenceRepository.countByAlertIdAndState(alertId, PreferenceState.SNOOZED);

        metrics.setReadCount(readCount);
        metrics.setUnreadCount(unreadCount);
        metrics.setSnoozedCount(snoozedCount);

        // Calculate total deliveries and engagement rate
        Long totalDeliveries = readCount + unreadCount + snoozedCount;
        metrics.setTotalDeliveries(totalDeliveries);

        if (totalDeliveries > 0) {
            // Engagement = (read + snoozed) / total * 100
            metrics.setEngagementRate((double) (readCount + snoozedCount) / totalDeliveries * 100);
        } else {
            metrics.setEngagementRate(0.0);
        }

        return metrics;
    }
}