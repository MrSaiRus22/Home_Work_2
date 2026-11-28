package com.example.notificationservice.controller;

import com.example.notificationservice.service.EmailService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public void sendManualEmail(@RequestParam String email, @RequestParam String message) {
        emailService.sendEmail(email, "Уведомление", message);
    }
}