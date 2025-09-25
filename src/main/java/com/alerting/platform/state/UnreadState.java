// UnreadState.java
package com.alerting.platform.state;

import com.alerting.platform.entity.UserAlertPreference;
import com.alerting.platform.enums.PreferenceState;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Slf4j
public class UnreadState implements AlertPreferenceState {

    @Override
    public void markAsRead(UserAlertPreference preference) {
        preference.setState(PreferenceState.READ);
        preference.setUpdatedAt(LocalDateTime.now());
        log.info("Marked alert as read for user: {}", preference.getUser().getUsername());
    }

    @Override
    public void markAsUnread(UserAlertPreference preference) {
        log.info("Alert is already unread for user: {}", preference.getUser().getUsername());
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
        return "UNREAD";
    }
}
