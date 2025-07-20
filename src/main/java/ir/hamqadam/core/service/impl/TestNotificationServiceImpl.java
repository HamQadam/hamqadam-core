package ir.hamqadam.core.service.impl;


import ir.hamqadam.core.controller.dto.UserListResponse;
import ir.hamqadam.core.model.NotificationUser;
import ir.hamqadam.core.model.SendMessageRequest;
import ir.hamqadam.core.service.impl.EmailServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class TestNotificationServiceImpl {

    @Value("${telegram.bot.api.base-url}")
    private String telegramApiBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final EmailServiceImpl emailService;

    public TestNotificationServiceImpl(EmailServiceImpl emailService) {
        this.emailService = emailService;
    }

    public List<NotificationUser> fetchTelegramUsers() {
        String url = telegramApiBaseUrl + "/users";

        UserListResponse response = restTemplate.getForObject(url, UserListResponse.class);
        assert response != null;
        List<NotificationUser> users = response.getUsers();

        return users != null ? users : Collections.emptyList();
    }

    public String sendMessage(SendMessageRequest request) {
        System.out.println("Sending message to: " + request.getRecipient() + "; " + request.getMessage());
        if (request.getRecipient().contains("@")) {
            // It's an email
            emailService.sendEmail(request.getRecipient(), "Notification", request.getMessage());
            return "Email sent to " + request.getRecipient();
        } else {
            // It's Telegram chat ID or username
            String url = telegramApiBaseUrl + "/send-message";
            Map<String, Object> body = new HashMap<>();
            body.put("chat_id", request.getRecipient());
            body.put("text", request.getMessage());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            return "Telegram message sent: " + response.getBody();
        }
    }
}
