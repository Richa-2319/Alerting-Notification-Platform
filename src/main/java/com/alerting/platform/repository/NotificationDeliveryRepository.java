// NotificationDeliveryRepository.java
package com.alerting.platform.repository;

import com.alerting.platform.entity.NotificationDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, Long> {

    List<NotificationDelivery> findByUserId(Long userId);

    List<NotificationDelivery> findByAlertId(Long alertId);

    @Query("SELECT COUNT(nd) FROM NotificationDelivery nd WHERE nd.delivered = true")
    Long countDeliveredNotifications();

    @Query("SELECT COUNT(nd) FROM NotificationDelivery nd")
    Long countTotalNotifications();

    @Query("SELECT nd FROM NotificationDelivery nd WHERE nd.user.id = :userId AND nd.sentAt >= :since")
    List<NotificationDelivery> findByUserIdSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}