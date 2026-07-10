package com.sumit.assignment_indiagold.strategy.impl;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.entity.User;
import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.strategy.NotificationChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailNotificationService implements NotificationChannelService {

    @Override
    public boolean supports(NotificationChannel channel) {
        return NotificationChannel.EMAIL == channel;
    }

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("User does not have a valid email address configured.");
        }
        
        // Mock integration
        log.info("EMAIL sent to {}. Title: {}, Body: {}", user.getEmail(), request.getTitle(), request.getBody());
    }
}
