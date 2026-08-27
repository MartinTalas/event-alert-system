# Event Alert System - Architecture Overview

## Technology Stack
- **Java 25**
- **Spring Boot 4.1.1**
- **H2 Database** (embedded)
- **Spring Data JPA**
- **Spring Web** (REST APIs)
- **Spring Scheduling** (for mock event generation)

## Core Domain Entities

### User
Represents a user in the system who can receive notifications.

```java
- id: Long (primary key)
- name: String
- email: String
- slackWebhookUrl: String (nullable)
```

### Event
Represents an external event that may trigger alerts.

```java
- id: Long (primary key)
- title: String
- description: String
- category: EventCategory (NEWS, MARKET, DISASTER)
- severity: EventSeverity (INFO, WARNING, CRITICAL)
- timestamp: LocalDateTime
```

### AlertRule
Defines when and how a user should be notified about events.

```java
- id: Long (primary key)
- userId: Long (foreign key to User)
- category: EventCategory (NEWS, MARKET, DISASTER)
- minSeverity: EventSeverity (INFO, WARNING, CRITICAL)
- channel: ChannelType (EMAIL, SLACK)
- enabled: Boolean
```

### NotificationLog
Tracks all notification attempts for audit and monitoring.

```java
- id: Long (primary key)
- eventId: Long (foreign key to Event)
- userId: Long (foreign key to User)
- channel: ChannelType (EMAIL, SLACK)
- status: NotificationStatus (SUCCESS, FAILED)
- sentAt: LocalDateTime
- errorMessage: String (nullable)
```

## Core Components & Design Patterns

### 1. Event Import Service
**Pattern**: Strategy Pattern (Push-based)

Abstract base class `EventSource` defines the contract for receiving and processing events from various sources. Concrete implementations:
- `RestEventImportProvider`: Receives events from external REST APIs via webhooks or polling and pushes them to the processor
- `ScheduledMockEventProvider`: Generates mock events on a schedule and pushes them directly to the processor for demo/POC purposes

Both implementations receive or generate an Event and pass it directly to `EventProcessorService.processEvent(Event event)` for immediate processing. This push-based, event-driven design allows seamless addition of new event sources (e.g., Kafka consumer, WebSocket listener, RSS feed parser) without modifying core processing logic.

### 2. Processor Service
**Pattern**: Central Processing Engine

The `EventProcessorService` is the core engine that:
- Receives events directly from EventSource implementations via `processEvent(Event event)` method
- Queries H2 database for active AlertRules matching the event's category and severity
- Delegates notification sending to the Notification Service
- Ensures all notifications are logged via NotificationLog

### 3. Notification Service
**Pattern**: Strategy Pattern

Interface `NotificationChannel` defines the contract for sending notifications. Concrete implementations:
- `EmailNotificationService`: Sends email notifications via SMTP
- `SlackNotificationService`: Sends Slack notifications via webhook URLs

Future channels (Teams, SMS, Discord) can be added by implementing the `NotificationChannel` interface without modifying existing code.

### 4. Admin API
**Pattern**: RESTful Service Layer

REST Controller and Service for administrative functions:
- View all notification logs with filtering
- View all alert rules with filtering
- Enable/disable alert rules
- Monitor system health and statistics

Prioritizes backend engineering over custom frontend UI for initial delivery.

## Mermaid Class Diagram

```mermaid
classDiagram
    class User {
        -Long id
        -String name
        -String email
        -String slackWebhookUrl
    }
    
    class Event {
        -Long id
        -String title
        -String description
        -EventCategory category
        -EventSeverity severity
        -LocalDateTime timestamp
    }
    
    class AlertRule {
        -Long id
        -Long userId
        -EventCategory category
        -EventSeverity minSeverity
        -ChannelType channel
        -Boolean enabled
    }
    
    class NotificationLog {
        -Long id
        -Long eventId
        -Long userId
        -ChannelType channel
        -NotificationStatus status
        -LocalDateTime sentAt
        -String errorMessage
    }
    
    class ChannelType {
        <<enumeration>>
        EMAIL
        SLACK
    }
    
    class EventSource {
        <<abstract>>
        +processEvent(Event event)
    }
    
    class RestEventImportProvider {
        +processEvent(Event event)
    }
    
    class ScheduledMockEventProvider {
        +processEvent(Event event)
    }
    
    class EventProcessorService {
        +processEvent(Event event)
    }
    
    class NotificationChannel {
        <<interface>>
        +sendNotification(User user, Event event) boolean
    }
    
    class EmailNotificationService {
        +sendNotification(User user, Event event) boolean
    }
    
    class SlackNotificationService {
        +sendNotification(User user, Event event) boolean
    }
    
    User "1" --> "*" AlertRule : has
    Event "1" --> "*" NotificationLog : generates
    User "1" --> "*" NotificationLog : receives
    EventSource <|-- RestEventImportProvider
    EventSource <|-- ScheduledMockEventProvider
    RestEventImportProvider --> EventProcessorService : pushes events
    ScheduledMockEventProvider --> EventProcessorService : pushes events
    NotificationChannel <|.. EmailNotificationService
    NotificationChannel <|.. SlackNotificationService
```

## Mermaid Sequence Diagram

```mermaid
sequenceDiagram
    participant ExternalAPI as External REST API
    participant RestProvider as RestEventImportProvider
    participant MockProvider as ScheduledMockEventProvider
    participant Processor as EventProcessorService
    participant DB as H2 Database
    participant Notification as Notification Service
    participant Email as Email Service
    participant Slack as Slack Service
    participant Log as Notification Log

    Note over RestProvider,MockProvider: Event Sources push events to Processor
    
    ExternalAPI->>RestProvider: Webhook/poll triggers event
    RestProvider->>RestProvider: Create Event object
    RestProvider->>Processor: processEvent(Event)
    
    MockProvider->>MockProvider: Generate mock Event (scheduled)
    MockProvider->>Processor: processEvent(Event)
    
    Processor->>DB: Query active AlertRules (category, severity)
    DB-->>Processor: Return matching AlertRules
    
    loop For each matching AlertRule
        Processor->>DB: Get User details
        DB-->>Processor: Return User
        Processor->>Notification: Send notification (User, Event, Channel)
        
        alt Channel is EMAIL
            Notification->>Email: Send email
            Email-->>Notification: Success/Failure
        else Channel is SLACK
            Notification->>Slack: Send Slack message
            Slack-->>Notification: Success/Failure
        end
        
        Notification->>Log: Log notification attempt
        Log->>DB: Save NotificationLog entry
    end
```

## Data Flow Summary

1. **Event Import**: Events are pushed directly to EventProcessorService by EventSource implementations (REST API webhook/poll or scheduled mock generator)
2. **Rule Matching**: Processor Service queries H2 DB for AlertRules matching event category and severity thresholds
3. **Notification Dispatch**: For each matching rule, Notification Service uses the appropriate channel strategy (Email or Slack)
4. **Audit Logging**: All notification attempts are logged to NotificationLog for monitoring and troubleshooting
5. **Admin Oversight**: Admin API provides visibility into rules, logs, and system health

## Extensibility Points

1. **New Event Sources**: Implement `EventSource` abstract class and call `EventProcessorService.processEvent(Event)` (e.g., Kafka consumer, RSS feed parser, WebSocket listener)
2. **New Notification Channels**: Implement `NotificationChannel` interface (e.g., Teams, SMS, Discord)
3. **New Event Categories**: Add to `EventCategory` enum and update AlertRule matching logic
4. **New Severity Levels**: Add to `EventSeverity` enum and update AlertRule matching logic
