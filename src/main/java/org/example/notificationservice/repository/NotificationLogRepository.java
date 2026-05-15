package org.example.notificationservice.repository;



import org.example.notificationservice.entity.NotificationLog;

import org.example.notificationservice.util.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByRecipientEmail(String email);
    List<NotificationLog> findByStatus(NotificationStatus status);
    List<NotificationLog> findByType(String type);
}