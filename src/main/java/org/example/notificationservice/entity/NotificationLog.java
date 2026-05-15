package org.example.notificationservice.entity;



import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.example.notificationservice.util.NotificationStatus;

@Entity
@Table(name = "notification_logs")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationLog extends BaseEntity {

    @Column(nullable = false)
    String recipientEmail;

    @Column(nullable = false)
    String type;

    @Column(columnDefinition = "TEXT")
    String subject;

    @Column(columnDefinition = "TEXT")
    String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    NotificationStatus status = NotificationStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    String errorMessage;
}