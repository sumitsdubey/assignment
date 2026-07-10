package com.sumit.assignment_indiagold.strategy.impl;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.entity.User;
import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.strategy.NotificationChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class InAppNotificationService implements NotificationChannelService {

    @Override
    public boolean supports(NotificationChannel channel) {
        return NotificationChannel.IN_APP == channel;
    }

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        // Mock integration
        log.info("In-App notification created for user ID: {}. Title: {}, Body: {}", user.getId(), request.getTitle(), request.getBody());
    }
}
