// ReadState.java
package com.alerting.platform.state;

import com.alerting.platform.entity.UserAlertPreference;
import com.alerting.platform.enums.PreferenceState;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
public class ReadState implements AlertPreferenceState {

    @Override
    public void markAsRead(UserAlertPreference preference) {
        log.info("Alert is already read for user: {}", preference.getUser().getUsername());
    }

    @Override
    public void markAsUnread(UserAlertPreference preference) {
        preference.setState(PreferenceState.UNREAD);
        preference.setUpdatedAt(LocalDateTime.now());
        log.info("Marked alert as unread for user: {}", preference.getUser().getUsername());
    }

    @Override
    public void snooze(UserAlertPreference preference) {
        preference.setState(PreferenceState.SNOOZED);
        preference.setSnoozedUntil(LocalDateTime.now().plusDays(1));
        preference.setUpdatedAt(LocalDateTime.now());
        log.info("Snoozed alert for user: {}", preference.getUser().getUsername());
    }

    @Override
    public String getStateName() {
        return "READ";
    }
}
