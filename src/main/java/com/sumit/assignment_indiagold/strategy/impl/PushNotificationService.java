package com.sumit.assignment_indiagold.strategy.impl;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.entity.User;
import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.strategy.NotificationChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PushNotificationService implements NotificationChannelService {

    @Override
    public boolean supports(NotificationChannel channel) {
        return NotificationChannel.PUSH == channel;
    }

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        if (user.getDeviceToken() == null || user.getDeviceToken().isBlank()) {
            throw new IllegalArgumentException("User does not have a valid device token for push notifications.");
        }
        
        // Mock integration
        log.info("Push notification sent to device {}. Title: {}, Body: {}", user.getDeviceToken(), request.getTitle(), request.getBody());
    }
}
