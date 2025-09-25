// SnoozedState.java
package com.alerting.platform.state;

import com.alerting.platform.entity.UserAlertPreference;
import com.alerting.platform.enums.PreferenceState;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
public class SnoozedState implements AlertPreferenceState {

    @Override
    public void markAsRead(UserAlertPreference preference) {
        preference.setState(PreferenceState.READ);
        preference.setSnoozedUntil(null);
        preference.setUpdatedAt(LocalDateTime.now());
        log.info("Marked snoozed alert as read for user: {}", preference.getUser().getUsername());
    }

    @Override
    public void markAsUnread(UserAlertPreference preference) {
        preference.setState(PreferenceState.UNREAD);
        preference.setSnoozedUntil(null);
        preference.setUpdatedAt(LocalDateTime.now());
        log.info("Marked snoozed alert as unread for user: {}", preference.getUser().getUsername());
    }

    @Override
    public void snooze(UserAlertPreference preference) {
        // Extend snooze period
        preference.setSnoozedUntil(LocalDateTime.now().plusDays(1));
        preference.setUpdatedAt(LocalDateTime.now());
        log.info("Extended snooze for alert for user: {}", preference.getUser().getUsername());
    }

    @Override
    public String getStateName() {
        return "SNOOZED";
    }
}