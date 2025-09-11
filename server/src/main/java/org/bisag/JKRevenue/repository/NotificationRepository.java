package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
