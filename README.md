***Note:*** During the whole generation of this project I tried to review strictly. Mostly when I rejected something that the AI gave to me, I wrote manually, because it looked faster and safer. I wrote most of the prompts in early state.
This means, after I generated the architecture md, I tried to create a story of my orders. so later I had just modify them a bit, if it was required. Fortunately there were only a few halucitanions. I hope I could show the steps and decisions correctly, those were also generated into the md file by my prompts, where I explained my decisions to the AI.
---

# Event Alert System

A Spring Boot-based event notification system that processes incoming events, evaluates alert rules, and dynamically routes notifications through Slack or Email channels with intelligent fallback logic.

## Core Features

### Event Processing
- REST API endpoint (`POST /api/v1/events`) for receiving event notifications
- Events are validated and persisted to H2 embedded database
- Support for three event categories: NEWS, MARKET, DISASTER
- Three severity levels: INFO, WARNING, CRITICAL

### Alert Rules Evaluation
- Users define alert rules specifying which events they want to receive notifications for
- Rules are configured per user, category, and minimum severity threshold
- Severity matching uses ordinal comparison: a rule with `minSeverity=WARNING` matches WARNING and CRITICAL events
- Rules are fetched by category and filtered in-memory to avoid Hibernate JPQL enum comparison issues

### Dynamic Channel Routing
- **Strategy Pattern**: Separate implementations for Slack and Email notification channels
- **Rule-Based Selection**: The AlertRule's configured channel preference is the primary decision factor
- **Intelligent Fallback**: When Slack is configured but the user lacks a webhook URL, the system automatically falls back to Email
- **Channel Logging**: NotificationLog records the actual channel used for each notification attempt

### Notification Logging
- All notification attempts are logged with event ID, user ID, channel used, status, and timestamp
- Enables audit trail and troubleshooting of notification delivery

### Scheduled Event Generator
- Background scheduler generates test events every 20 seconds
- Simulates external event sources (e.g., Kafka) without requiring infrastructure
- Randomly generates different event types for comprehensive testing

## Architecture Decisions

### Monolithic with Embedded H2
- Chosen for rapid development and demo/POC purposes
- Eliminates external database setup overhead
- Data seeded via Liquibase migrations on startup

### Push-Based Event Processing
- Event sources push events directly to the processing service
- More natural event-driven flow compared to pull-based polling
- Supports both REST API and scheduled generation

### Java-Based Severity Filtering
- AlertRuleRepository uses simple category-only query to avoid Hibernate SQM ConversionException
- Severity filtering performed in Java using reliable ordinal comparison
- Performance trade-off acceptable for POC scale

### Notification Channel Strategy Pattern
- Decouples channel-specific logic from core processing
- Easy to add new channels (Teams, SMS, etc.) without modifying existing code
- Maintains clean separation of concerns

## Trade-offs

**Testing**: Due to a strict and tight deadline, comprehensive unit and integration tests were intentionally omitted. The focus was entirely placed on delivering a stable, fully functional core backend architecture. Future iterations should add test coverage for reliability.

**Database**: H2 embedded database is suitable for POC/demo but not production workloads. Migration to PostgreSQL/MySQL would be required for production deployment.

**Performance**: In-memory severity filtering after fetching category rules is acceptable for POC scale but may need optimization for high-volume scenarios.

## Getting Started

### Prerequisites
- Java 25
- Maven 3.x

### Running the Application
```bash
mvn spring-boot:run
```

The application will:
- Start on port 8080
- Initialize H2 database with sample users and alert rules
- Enable H2 console at `/h2-console`
- Begin generating scheduled events every 20 seconds

### API Usage

**Create Event**
```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d @examples/create-info-event.json
```

Sample JSON files are provided in the `examples/` directory for different event types and validation testing.

### H2 Console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:eventalertsystem`
- Username: `sa`
- Password: (leave empty)

## Project Structure
```
src/main/java/com/martintalas/eventalertsystem/
├── controller/          # REST endpoints
├── dto/                 # Data transfer objects
├── domain/model/        # JPA entities and enums
├── exception/           # Global exception handling
├── repository/          # Spring Data JPA repositories
└── service/             # Business logic and notification channels
```

## Documentation
- `ARCHITECTURE.md` - Detailed system architecture and design patterns
- `DECISION_LOG.md` - Record of architectural decisions and trade-offs
- `PROMPT_HISTORY.md` - Development history and phase implementations

---

**Note**: This README was generated by the AI assistant to analyze and document the project structure instantly, fitting the urgent deadline constraints. The AI can map the entire codebase and generate comprehensive documentation much faster than manual authoring would allow.
