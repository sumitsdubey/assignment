# Notification System

An industry-grade unified backend notification service built with Java 21 and Spring Boot 3.x.

## Architecture & Structural Approach
The application is built using a Clean, Layered Architecture to enforce a separation of concerns:
- **Controllers:** Validate API boundaries and define HTTP endpoints (`NotificationController`).
- **Services:** Execute core business rules, resolve preferences, and iterate over channels (`NotificationServiceImpl`).
- **Strategies & Factory:** Isolate the implementation details for each channel, avoiding bloated switch/if-else blocks (`NotificationChannelService`, `NotificationChannelFactory`).
- **Repositories & Entities:** Map domain models (`User`, `UserPreference`, `NotificationHistory`) to MySQL using Hibernate and Spring Data JPA.

*Note: For a detailed visual representation of the design, check the **System Design (system_design.md)** documentation which contains both the Class Diagram and the Entity-Relationship (ER) Diagram.*

### Design Patterns & Principles
- **Strategy Pattern:** `NotificationChannelService` interface handles different channels (EMAIL, SMS, PUSH, IN_APP) seamlessly. 
- **Factory Pattern:** `NotificationChannelFactory` dynamically resolves and provides the correct channel implementation at runtime.
- **SOLID Principles:** Single Responsibility is maintained (e.g., `EmailNotificationService` only knows about sending emails).
- **Database:** H2 In-Memory Database via Hibernate / Spring Data JPA.
- **Validation:** Jakarta Validation is used on the controller boundaries to prevent invalid data from reaching core services.
- **Exception Handling:** Handled centrally using `@RestControllerAdvice`.
- **Asynchronous Execution:** Async configuration is enabled. 

## Testing
Core business logic (notification routing, skipped channels, and partial failures) is heavily verified using JUnit 5 and Mockito in `NotificationServiceImplTest`. You can run the unit tests using:
```bash
mvn clean test
```

## Setup & Run
1. No database installation is required as the application uses an in-memory **H2 Database**.
2. Run `mvn clean install` to build.
3. Run `mvn spring-boot:run` to start the application on port `8080`.
4. You can view the database console by navigating to `http://localhost:8080/h2-console` in your browser (JDBC URL: `jdbc:h2:mem:notification_db`, Username: `sa`, Password: `[blank]`).

## Sample API Request

```bash
curl -X POST http://localhost:8080/api/notifications \
-H "Content-Type: application/json" \
-d '{
    "userId": 1,
    "title": "Welcome",
    "body": "Thanks for joining us.",
    "channels": [
        "EMAIL",
        "SMS",
        "PUSH",
        "IN_APP"
    ]
}'
```

## Sample Response
```json
{
    "userId": 1,
    "processedChannels": [
        {
            "channel": "EMAIL",
            "status": "SUCCESS"
        },
        {
            "channel": "SMS",
            "status": "SUCCESS"
        },
        {
            "channel": "PUSH",
            "status": "SUCCESS"
        },
        {
            "channel": "IN_APP",
            "status": "SUCCESS"
        }
    ]
}
```
