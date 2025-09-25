// UserService.java
package com.alerting.platform.service;

import com.alerting.platform.dto.UserDto;
import com.alerting.platform.entity.Alert;
import com.alerting.platform.entity.UserAlertPreference;
import com.alerting.platform.enums.PreferenceState;
import com.alerting.platform.repository.UserAlertPreferenceRepository;
import com.alerting.platform.repository.UserRepository;
import com.alerting.platform.state.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserAlertPreferenceRepository preferenceRepository;

    public List<UserDto.ActiveAlertsResponse> getActiveAlertsForUser(Long userId) {
        List<UserAlertPreference> preferences = preferenceRepository.findByUserId(userId);

        return preferences.stream()
                .filter(pref -> isAlertActive(pref.getAlert()))
                .map(this::convertToActiveAlertResponse)
                .collect(Collectors.toList());
    }

    public List<UserDto.AlertPreferenceResponse> getUserAlertPreferences(Long userId) {
        List<UserAlertPreference> preferences = preferenceRepository.findByUserId(userId);

        return preferences.stream()
                .map(this::convertToPreferenceResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAlertAsRead(Long userId, Long alertId) {
        UserAlertPreference preference = preferenceRepository.findByUserIdAndAlertId(userId, alertId)
                .orElseThrow(() -> new RuntimeException("User alert preference not found"));

        AlertPreferenceState state = getStateHandler(preference.getState());
        state.markAsRead(preference);

        preferenceRepository.save(preference);
        log.info("Marked alert {} as read for user {}", alertId, userId);
    }

    @Transactional
    public void markAlertAsUnread(Long userId, Long alertId) {
        UserAlertPreference preference = preferenceRepository.findByUserIdAndAlertId(userId, alertId)
                .orElseThrow(() -> new RuntimeException("User alert preference not found"));

        AlertPreferenceState state = getStateHandler(preference.getState());
        state.markAsUnread(preference);

        preferenceRepository.save(preference);
        log.info("Marked alert {} as unread for user {}", alertId, userId);
    }

    @Transactional
    public void snoozeAlert(Long userId, Long alertId) {
        UserAlertPreference preference = preferenceRepository.findByUserIdAndAlertId(userId, alertId)
                .orElseThrow(() -> new RuntimeException("User alert preference not found"));

        AlertPreferenceState state = getStateHandler(preference.getState());
        state.snooze(preference);

        preferenceRepository.save(preference);
        log.info("Snoozed alert {} for user {}", alertId, userId);
    }

    public List<UserDto.AlertPreferenceResponse> getSnoozedAlertsForUser(Long userId) {
        List<UserAlertPreference> snoozedPreferences =
                preferenceRepository.findByUserIdAndState(userId, PreferenceState.SNOOZED);

        return snoozedPreferences.stream()
                .map(this::convertToPreferenceResponse)
                .collect(Collectors.toList());
    }

    private boolean isAlertActive(Alert alert) {
        LocalDateTime now = LocalDateTime.now();
        return alert.getStatus().name().equals("ACTIVE") &&
                (alert.getExpiryTime() == null || alert.getExpiryTime().isAfter(now));
    }

    private AlertPreferenceState getStateHandler(PreferenceState state) {
        switch (state) {
            case READ:
                return new ReadState();
            case UNREAD:
                return new UnreadState();
            case SNOOZED:
                return new SnoozedState();
            default:
                throw new IllegalArgumentException("Unknown preference state: " + state);
        }
    }

    private UserDto.ActiveAlertsResponse convertToActiveAlertResponse(UserAlertPreference preference) {
        Alert alert = preference.getAlert();
        UserDto.ActiveAlertsResponse response = new UserDto.ActiveAlertsResponse();
        response.setAlertId(alert.getId());
        response.setTitle(alert.getTitle());
        response.setMessage(alert.getMessage());
        response.setSeverity(alert.getSeverity().name());
        response.setState(preference.getState());
        response.setCanSnooze(preference.getState() != PreferenceState.SNOOZED);
        response.setExpiryTime(alert.getExpiryTime());
        return response;
    }

    private UserDto.AlertPreferenceResponse convertToPreferenceResponse(UserAlertPreference preference) {
        UserDto.AlertPreferenceResponse response = new UserDto.AlertPreferenceResponse();
        response.setAlertId(preference.getAlert().getId());
        response.setAlertTitle(preference.getAlert().getTitle());
        response.setAlertMessage(preference.getAlert().getMessage());
        response.setState(preference.getState());
        response.setLastReminderSent(preference.getLastReminderSent());
        response.setSnoozedUntil(preference.getSnoozedUntil());
        response.setCreatedAt(preference.getCreatedAt());
        return response;
    }
}