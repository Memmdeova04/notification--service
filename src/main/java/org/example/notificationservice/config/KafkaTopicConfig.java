package org.example.notificationservice.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic emailNotificationsTopic() {
        return TopicBuilder.name("email-notifications")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic appealNotificationsTopic() {
        return TopicBuilder.name("appeal-notifications")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic materialNotificationsTopic() {
        return TopicBuilder.name("material-notifications")
                .partitions(1)
                .replicas(1)
                .build();
    }
}