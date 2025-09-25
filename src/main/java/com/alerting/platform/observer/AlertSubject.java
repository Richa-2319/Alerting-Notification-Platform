// Observer Pattern - AlertSubject.java
package com.alerting.platform.observer;

import com.alerting.platform.entity.Alert;

import java.util.List;

public interface AlertSubject {
    void addObserver(AlertObserver observer);
    void removeObserver(AlertObserver observer);
    void notifyObservers(Alert alert, String eventType);
}
