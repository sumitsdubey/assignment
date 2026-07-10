package com.sumit.assignment_indiagold.service.impl;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.dto.response.ChannelStatusResponse;
import com.sumit.assignment_indiagold.dto.response.NotificationResponse;
import com.sumit.assignment_indiagold.entity.User;
import com.sumit.assignment_indiagold.entity.UserPreference;
import com.sumit.assignment_indiagold.enums.NotificationChannel;
import com.sumit.assignment_indiagold.enums.NotificationStatus;
import com.sumit.assignment_indiagold.factory.NotificationChannelFactory;
import com.sumit.assignment_indiagold.repository.NotificationHistoryRepository;
import com.sumit.assignment_indiagold.repository.UserRepository;
import com.sumit.assignment_indiagold.strategy.NotificationChannelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationHistoryRepository notificationHistoryRepository;

    @Mock
    private NotificationChannelFactory notificationChannelFactory;

    @Mock
    private NotificationChannelService emailService;

    @Mock
    private NotificationChannelService smsService;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User testUser;
    private UserPreference testPreference;

    @BeforeEach
    void setUp() {
        testPreference = new UserPreference(1L, null, true, false, true, true);
        testUser = new User(1L, "Alice", "alice@example.com", "12345", "token1", testPreference);
        testPreference.setUser(testUser);
    }

    @Test
    void testDispatchNotifications_SuccessAndSkipped() throws Exception {
        // Arrange
        NotificationRequest request = new NotificationRequest(1L, "Title", "Body", List.of(NotificationChannel.EMAIL, NotificationChannel.SMS));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(notificationChannelFactory.getService(NotificationChannel.EMAIL)).thenReturn(emailService);

        // Act
        NotificationResponse response = notificationService.dispatchNotifications(request);

        // Assert
        assertEquals(1L, response.getUserId());
        assertEquals(2, response.getProcessedChannels().size());

        ChannelStatusResponse emailStatus = response.getProcessedChannels().stream()
                .filter(c -> c.getChannel() == NotificationChannel.EMAIL).findFirst().orElseThrow();
        assertEquals(NotificationStatus.SUCCESS, emailStatus.getStatus());

        ChannelStatusResponse smsStatus = response.getProcessedChannels().stream()
                .filter(c -> c.getChannel() == NotificationChannel.SMS).findFirst().orElseThrow();
        assertEquals(NotificationStatus.SKIPPED, smsStatus.getStatus());

        verify(emailService, times(1)).send(testUser, request);
        verify(notificationHistoryRepository, times(2)).save(any()); // 1 success, 1 skipped
    }

    @Test
    void testDispatchNotifications_PartialFailure() throws Exception {
        // Arrange
        testPreference.setSmsEnabled(true);
        NotificationRequest request = new NotificationRequest(1L, "Title", "Body", List.of(NotificationChannel.EMAIL, NotificationChannel.SMS));
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(notificationChannelFactory.getService(NotificationChannel.EMAIL)).thenReturn(emailService);
        when(notificationChannelFactory.getService(NotificationChannel.SMS)).thenReturn(smsService);
        
        doThrow(new RuntimeException("SMS Gateway Down")).when(smsService).send(testUser, request);

        // Act
        NotificationResponse response = notificationService.dispatchNotifications(request);

        // Assert
        assertEquals(2, response.getProcessedChannels().size());

        ChannelStatusResponse emailStatus = response.getProcessedChannels().stream()
                .filter(c -> c.getChannel() == NotificationChannel.EMAIL).findFirst().orElseThrow();
        assertEquals(NotificationStatus.SUCCESS, emailStatus.getStatus());

        ChannelStatusResponse smsStatus = response.getProcessedChannels().stream()
                .filter(c -> c.getChannel() == NotificationChannel.SMS).findFirst().orElseThrow();
        assertEquals(NotificationStatus.FAILED, smsStatus.getStatus());

        verify(emailService, times(1)).send(testUser, request);
        verify(smsService, times(1)).send(testUser, request);
        verify(notificationHistoryRepository, times(2)).save(any()); // 1 success, 1 failed
    }
}
