
// AlertObserver.java
package com.alerting.platform.observer;

import com.alerting.platform.entity.Alert;

public interface AlertObserver {
    void update(Alert alert, String eventType);
}