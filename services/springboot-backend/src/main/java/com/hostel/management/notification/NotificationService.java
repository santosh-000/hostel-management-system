package com.hostel.management.notification;

import com.hostel.management.common.ApiException;
import com.hostel.management.notification.dto.NotificationResponse;
import com.hostel.management.notification.dto.SendSmsRequest;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final String accountSid;
    private final String authToken;
    private final String fromPhoneNumber;

    public NotificationService(
            NotificationRepository notifications,
            @Value("${app.twilio.account-sid:}") String accountSid,
            @Value("${app.twilio.auth-token:}") String authToken,
            @Value("${app.twilio.phone-number:}") String fromPhoneNumber) {
        this.notifications = notifications;
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromPhoneNumber = fromPhoneNumber;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications() {
        return notifications.findAllByOrderByCreatedAtDesc().stream()
                .map(NotificationResponse::from)
                .toList();
    }

    public NotificationResponse sendSms(SendSmsRequest request) {
        if (accountSid.isBlank() || authToken.isBlank() || fromPhoneNumber.isBlank()) {
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE, "SMS provider credentials are not configured");
        }
        String to = request.phone().startsWith("+") ? request.phone() : "+91" + request.phone();
        try {
            var client = new TwilioRestClient.Builder(accountSid, authToken).build();
            Message sent = Message.creator(
                            new PhoneNumber(to), new PhoneNumber(fromPhoneNumber), request.message().trim())
                    .create(client);
            return NotificationResponse.from(
                    notifications.save(new Notification(to, request.message().trim(), sent.getSid())));
        } catch (com.twilio.exception.ApiException exception) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "SMS provider rejected the request");
        }
    }
}
