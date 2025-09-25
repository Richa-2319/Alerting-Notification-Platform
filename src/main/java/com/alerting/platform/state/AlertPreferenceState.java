// State Pattern - AlertPreferenceState.java
package com.alerting.platform.state;

import com.alerting.platform.entity.UserAlertPreference;

public interface AlertPreferenceState {
    void markAsRead(UserAlertPreference preference);
    void markAsUnread(UserAlertPreference preference);
    void snooze(UserAlertPreference preference);
    String getStateName();
}