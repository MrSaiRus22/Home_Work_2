package com.example.notificationservice.service;

import com.example.notificationservice.dto.UserEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {
    private final EmailService emailService;

    public KafkaConsumerService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void consume(UserEvent event) {
        if ("CREATE".equals(event.getOperation())) {
            emailService.sendEmail(event.getEmail(), "Добро пожаловать!",
                    "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан.");
        } else if ("DELETE".equals(event.getOperation())) {
            emailService.sendEmail(event.getEmail(), "Аккаунт удален",
                    "Здравствуйте! Ваш аккаунт был удалён.");
        }
    }
}