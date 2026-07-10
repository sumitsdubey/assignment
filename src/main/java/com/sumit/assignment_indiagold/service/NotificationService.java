package com.sumit.assignment_indiagold.service;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.dto.response.NotificationResponse;


public interface NotificationService {

    NotificationResponse dispatchNotifications(NotificationRequest request);
}
