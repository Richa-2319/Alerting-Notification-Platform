// NotificationService.java
package com.alerting.platform.service;

import com.alerting.platform.entity.*;
import com.alerting.platform.enums.PreferenceState;
import com.alerting.platform.repository.*;
import com.alerting.platform.strategy.NotificationChannel;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final UserRepository userRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final UserAlertPreferenceRepository preferenceRepository;
    private final List<NotificationChannel> notificationChannels;

    private Map<String, NotificationChannel> channelMap;

    @PostConstruct
    private void initChannelMap() {
        this.channelMap = notificationChannels.stream()
                .collect(Collectors.toMap(NotificationChannel::getChannelType, ch -> ch));
    }

    @Transactional
    public void deliverAlertToTargetUsers(Alert alert) {
        List<User> targetUsers = getTargetUsersForAlert(alert);

        for (User user : targetUsers) {
            createOrUpdateUserPreference(user, alert);
            sendNotification(alert, user);
        }

        log.info("Delivered alert '{}' to {} users", alert.getTitle(), targetUsers.size());
    }

    private List<User> getTargetUsersForAlert(Alert alert) {
        List<User> targetUsers = new ArrayList<>();

        switch (alert.getVisibilityType()) {
            case ORGANIZATION:
                targetUsers = userRepository.findAll();
                break;
            case TEAM:
                if (alert.getTargetTeams() != null && !alert.getTargetTeams().isEmpty()) {
                    for (Team team : alert.getTargetTeams()) {
                        targetUsers.addAll(userRepository.findByTeamId(team.getId()));
                    }
                }
                break;
            case USER:
                if (alert.getTargetUsers() != null && !alert.getTargetUsers().isEmpty()) {
                    targetUsers.addAll(alert.getTargetUsers());
                }
                break;
        }

        return targetUsers;
    }

    private void createOrUpdateUserPreference(User user, Alert alert) {
        preferenceRepository.findByUserIdAndAlertId(user.getId(), alert.getId())
                .orElseGet(() -> {
                    UserAlertPreference preference = new UserAlertPreference();
                    preference.setUser(user);
                    preference.setAlert(alert);
                    preference.setState(PreferenceState.UNREAD);
                    return preferenceRepository.save(preference);
                });
    }

    private void sendNotification(Alert alert, User user) {
        String channelType = alert.getDeliveryType().name();
        NotificationChannel channel = channelMap.get(channelType);

        if (channel != null) {
            boolean sent = channel.sendNotification(alert, user);
            recordNotificationDelivery(alert, user, sent, null);
        } else {
            log.error("No notification channel found for type: {}", channelType);
            recordNotificationDelivery(alert, user, false, "Channel not found");
        }
    }

    private void recordNotificationDelivery(Alert alert, User user, boolean delivered, String failureReason) {
        NotificationDelivery delivery = new NotificationDelivery();
        delivery.setAlert(alert);
        delivery.setUser(user);
        delivery.setDeliveryType(alert.getDeliveryType());
        delivery.setDelivered(delivered);
        delivery.setFailureReason(failureReason);

        deliveryRepository.save(delivery);
    }

    public void handleAlertUpdate(Alert alert) {
        List<UserAlertPreference> activePreferences = preferenceRepository.findByAlertId(alert.getId())
                .stream()
                .filter(pref -> pref.getState() != PreferenceState.SNOOZED)
                .collect(Collectors.toList());

        for (UserAlertPreference preference : activePreferences) {
            sendNotification(alert, preference.getUser());
        }

        log.info("Re-delivered updated alert '{}' to {} users", alert.getTitle(), activePreferences.size());
    }

    @Transactional
    public void sendReminders() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(2);
        List<UserAlertPreference> usersNeedingReminders =
                preferenceRepository.findUsersNeedingReminders(cutoffTime);

        for (UserAlertPreference preference : usersNeedingReminders) {
            sendNotification(preference.getAlert(), preference.getUser());
            preference.setLastReminderSent(LocalDateTime.now());
            preferenceRepository.save(preference);
        }

        log.info("Sent {} reminder notifications", usersNeedingReminders.size());
    }

    @Transactional
    public void processExpiredSnoozes() {
        List<UserAlertPreference> expiredSnoozes =
                preferenceRepository.findExpiredSnoozes(LocalDateTime.now());

        for (UserAlertPreference preference : expiredSnoozes) {
            preference.setState(PreferenceState.UNREAD);
            preference.setSnoozedUntil(null);
            preferenceRepository.save(preference);
        }

        log.info("Processed {} expired snoozes", expiredSnoozes.size());
    }
}
