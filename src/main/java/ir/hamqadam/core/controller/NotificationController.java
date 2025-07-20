package ir.hamqadam.core.controller;

import ir.hamqadam.core.model.NotificationUser;
import ir.hamqadam.core.model.SendMessageRequest;
import ir.hamqadam.core.service.impl.TestNotificationServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public")
public class NotificationController {

    private final TestNotificationServiceImpl notificationService;

    public NotificationController(TestNotificationServiceImpl notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/users")
    public List<NotificationUser> getTelegramUsers() {
        return notificationService.fetchTelegramUsers();
    }

    @PostMapping("/send-message")
    public String sendMessage(@RequestBody SendMessageRequest request) {
        return notificationService.sendMessage(request);
    }
}
