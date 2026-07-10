package com.sumit.assignment_indiagold.controller;

import com.sumit.assignment_indiagold.dto.request.NotificationRequest;
import com.sumit.assignment_indiagold.dto.response.NotificationResponse;
import com.sumit.assignment_indiagold.service.NotificationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }



    @GetMapping("/health")
    public ResponseEntity<String> healthCheck(){
        return new ResponseEntity<String>("OK", HttpStatus.OK);
    }


    @PostMapping
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        log.info("API call received for /api/notifications. Payload: {}", request);
        NotificationResponse response = notificationService.dispatchNotifications(request);
        return ResponseEntity.ok(response);
    }
}
