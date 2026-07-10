package com.sumit.assignment_indiagold.strategy;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.entity.User;
import com.sumit.assignment_indiagold.enums.NotificationChannel;

/**
 * Interface defining the strategy for sending notifications via different channels.
 */
public interface NotificationChannelService {

    /**
     * Checks if this strategy supports the given channel.
     *
     * @param channel the channel to check
     * @return true if supported, false otherwise
     */
    boolean supports(NotificationChannel channel);

    /**
     * Sends the notification to the user.
     *
     * @param user    the target user
     * @param request the notification request details
     * @throws Exception if sending fails
     */
    void send(User user, NotificationRequest request) throws Exception;
}
