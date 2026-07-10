package com.sumit.assignment_indiagold.service.impl;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.dto.response.ChannelStatusResponse;
import com.sumit.assignment_indiagold.dto.response.NotificationResponse;
import com.sumit.assignment_indiagold.entity.NotificationHistory;
import com.sumit.assignment_indiagold.entity.User;
import com.sumit.assignment_indiagold.entity.UserPreference;
import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.enums.NotificationStatus;
import com.sumit.assignment_indiagold.exception.EntityNotFoundException;
import com.sumit.assignment_indiagold.factory.NotificationChannelFactory;
import com.sumit.assignment_indiagold.repository.NotificationHistoryRepository;
import com.sumit.assignment_indiagold.repository.UserRepository;
import com.sumit.assignment_indiagold.service.NotificationService;
import com.sumit.assignment_indiagold.strategy.NotificationChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    private final UserRepository userRepository;
    private final NotificationHistoryRepository notificationHistoryRepository;
    private final NotificationChannelFactory notificationChannelFactory;

    public NotificationServiceImpl(UserRepository userRepository,
                                   NotificationHistoryRepository notificationHistoryRepository,
                                   NotificationChannelFactory notificationChannelFactory) {
        this.userRepository = userRepository;
        this.notificationHistoryRepository = notificationHistoryRepository;
        this.notificationChannelFactory = notificationChannelFactory;
    }

    @Override
    @Transactional
    public NotificationResponse dispatchNotifications(NotificationRequest request) {
        log.info("Received request to dispatch notifications for User ID: {}", request.getUserId());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + request.getUserId()));

        UserPreference preference = user.getUserPreference();
        if (preference == null) {
            log.warn("User {} has no preferences configured, assuming all channels are disabled.", user.getId());
            preference = new UserPreference();
            preference.setEmailEnabled(false);
            preference.setSmsEnabled(false);
            preference.setPushEnabled(false);
            preference.setInAppEnabled(false);
        }

        List<ChannelStatusResponse> channelStatuses = new ArrayList<>();

        for (NotificationChannel channel : request.getChannels()) {
            NotificationStatus status = processChannel(user, preference, channel, request);
            channelStatuses.add(new ChannelStatusResponse(channel, status));
        }

        return new NotificationResponse(user.getId(), channelStatuses);
    }

    private NotificationStatus processChannel(User user, UserPreference preference, NotificationChannel channel, NotificationRequest request) {
        if (!isOptedIn(preference, channel)) {
            log.info("User {} opted out of {} channel. Skipping.", user.getId(), channel);
            saveHistory(user, channel, request, NotificationStatus.SKIPPED, "User opted out");
            return NotificationStatus.SKIPPED;
        }

        try {
            NotificationChannelService service = notificationChannelFactory.getService(channel);
            service.send(user, request);
            log.info("Successfully dispatched {} notification for User {}.", channel, user.getId());
            saveHistory(user, channel, request, NotificationStatus.SUCCESS, null);
            return NotificationStatus.SUCCESS;
        } catch (Exception ex) {
            log.error("Failed to dispatch {} notification for User {}: {}", channel, user.getId(), ex.getMessage());
            saveHistory(user, channel, request, NotificationStatus.FAILED, ex.getMessage());
            return NotificationStatus.FAILED;
        }
    }

    private boolean isOptedIn(UserPreference preference, NotificationChannel channel) {
        return switch (channel) {
            case EMAIL -> preference.isEmailEnabled();
            case SMS -> preference.isSmsEnabled();
            case PUSH -> preference.isPushEnabled();
            case IN_APP -> preference.isInAppEnabled();
        };
    }

    private void saveHistory(User user, NotificationChannel channel, NotificationRequest request, NotificationStatus status, String failureReason) {
        NotificationHistory history = NotificationHistory.builder()
                .user(user)
                .channel(channel)
                .title(request.getTitle())
                .body(request.getBody())
                .status(status)
                .failureReason(failureReason)
                .build();
        notificationHistoryRepository.save(history);
    }
}
