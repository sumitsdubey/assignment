# Notification System Design

This document contains the structural design diagrams for the Notification System application.

## Entity-Relationship (ER) Diagram

The system stores basic user profiles, their notification preferences, and a history of all dispatched notifications.

```mermaid
erDiagram
    users {
        bigint id PK
        varchar name
        varchar email
        varchar phone
        varchar deviceToken
    }
    
    user_preferences {
        bigint id PK
        bigint user_id FK "Unique"
        boolean emailEnabled
        boolean smsEnabled
        boolean pushEnabled
        boolean inAppEnabled
    }
    
    notification_histories {
        bigint id PK
        bigint user_id FK
        varchar channel
        varchar title
        varchar body
        varchar status
        varchar failureReason
        datetime createdAt
    }

    users ||--o| user_preferences : "has 1"
    users ||--o{ notification_histories : "has many"
```

## Class Diagram

The application is built using a clean, layered architecture employing the Strategy Pattern for channel dispatching.

```mermaid
classDiagram
    class NotificationController {
        -NotificationService notificationService
        +sendNotification(NotificationRequest request) ResponseEntity~NotificationResponse~
    }

    class NotificationService {
        <<interface>>
        +dispatchNotifications(NotificationRequest request) NotificationResponse
    }

    class NotificationServiceImpl {
        -UserRepository userRepository
        -NotificationHistoryRepository historyRepository
        -NotificationChannelFactory factory
        +dispatchNotifications(NotificationRequest request) NotificationResponse
    }

    class NotificationChannelFactory {
        -List~NotificationChannelService~ channelServices
        +getService(NotificationChannel channel) NotificationChannelService
    }

    class NotificationChannelService {
        <<interface>>
        +supports(NotificationChannel channel) boolean
        +send(User user, NotificationRequest request) void
    }

    class EmailNotificationService {
        +supports(NotificationChannel channel) boolean
        +send(User user, NotificationRequest request) void
    }

    class SmsNotificationService {
        +supports(NotificationChannel channel) boolean
        +send(User user, NotificationRequest request) void
    }
    
    class PushNotificationService {
        +supports(NotificationChannel channel) boolean
        +send(User user, NotificationRequest request) void
    }

    class InAppNotificationService {
        +supports(NotificationChannel channel) boolean
        +send(User user, NotificationRequest request) void
    }

    NotificationController --> NotificationService : invokes
    NotificationService <|.. NotificationServiceImpl : implements
    NotificationServiceImpl --> NotificationChannelFactory : uses
    NotificationChannelFactory --> NotificationChannelService : provides
    NotificationChannelService <|.. EmailNotificationService : implements
    NotificationChannelService <|.. SmsNotificationService : implements
    NotificationChannelService <|.. PushNotificationService : implements
    NotificationChannelService <|.. InAppNotificationService : implements
```
