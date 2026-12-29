package com.hostel.management.notification;

import com.hostel.management.common.ApiResponse;
import com.hostel.management.notification.dto.NotificationResponse;
import com.hostel.management.notification.dto.SendSmsRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasRole('ADMIN')")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getNotifications() {
        return notificationService.getNotifications();
    }

    @PostMapping("/sms")
    public ApiResponse<NotificationResponse> sendSms(@Valid @RequestBody SendSmsRequest request) {
        return ApiResponse.success("SMS sent successfully", notificationService.sendSms(request));
    }
}
