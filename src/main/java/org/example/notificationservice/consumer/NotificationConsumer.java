package org.example.notificationservice.consumer;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notificationservice.dto.NotificationEvent;
import org.example.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "email-notifications", groupId = "notification-group")
    public void consumeEmailNotification(Map<String, String> payload) {
        log.info("email-notifications topic-dən event alındı: {}", payload);
        try {
            NotificationEvent event = new NotificationEvent();
            event.setType(payload.get("type"));
            event.setEmail(payload.get("email"));
            event.setData(payload);
            notificationService.processEvent(event);
        } catch (Exception e) {
            log.error("email-notifications event işlənə bilmədi: {}", e.getMessage());
        }
    }


    @KafkaListener(topics = "appeal-notifications", groupId = "notification-group")
    public void consumeAppealNotification(Map<String, String> payload) {
        log.info("appeal-notifications topic-dən event alındı: {}", payload);
        try {
            NotificationEvent event = new NotificationEvent();
            event.setType("APPEAL_REPLY");
            event.setEmail(payload.get("email"));
            event.setData(payload);
            notificationService.processEvent(event);
        } catch (Exception e) {
            log.error("appeal-notifications event işlənə bilmədi: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "material-notifications", groupId = "notification-group")
    public void consumeMaterialNotification(Map<String, String> payload) {
        log.info("material-notifications topic-dən event alındı: {}", payload);
        try {
            NotificationEvent event = new NotificationEvent();
            event.setType("NEW_MATERIAL");
            event.setEmail(payload.get("email"));
            event.setData(payload);
            notificationService.processEvent(event);
        } catch (Exception e) {
            log.error("material-notifications event işlənə bilmədi: {}", e.getMessage());
        }
    }
}
