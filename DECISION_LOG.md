# Decision Log - Event Alert System

## Decision 1: Monolithic Spring Boot Architecture with Embedded H2 Database

**Status**: Accepted

**Context**: Need a deployable system for demo/POC purposes with minimal infrastructure setup overhead.

**Decision**: Use a monolithic Spring Boot application with embedded H2 database and automated data seeding on startup.

**Rationale**:
- **Simplicity**: Monolithic architecture reduces deployment complexity - single JAR file execution
- **Development Speed**: No need to manage separate microservices or external database infrastructure
- **Demo Focus**: For POC/demo purposes, embedded H2 with automated seeding provides immediate data availability
- **Future Migration**: Can be refactored to microservices with external PostgreSQL/MySQL if production requirements demand it

**Trade-offs**:
- **Pros**: Fast setup, no external dependencies, easy local development, quick deployment
- **Cons**: Limited scalability compared to distributed architecture, H2 not suitable for production workloads

**Alternatives Considered**:
- Microservices with PostgreSQL (rejected due to complexity for initial POC)
- Serverless functions (rejected due to cold start concerns for real-time event processing)

---

## Decision 2: Abstract EventSource with REST API + Scheduled Mock Producer (No Apache Kafka)

**Status**: Accepted

**Context**: Need a flexible event import mechanism that can handle real external APIs while also supporting demo scenarios without external infrastructure.

**Decision**: Implement abstract `EventSource` strategy with `RestEventImportProvider` for real API integration and `ScheduledMockEventProvider` for demo/POC event generation, avoiding Apache Kafka.

**Rationale**:
- **Decoupling**: Abstract EventSource interface keeps system decoupled from specific event sources
- **Demo Flexibility**: ScheduledMockEventProvider enables realistic demo without external event sources
- **Infrastructure Simplicity**: Avoids Kafka broker setup and maintenance overhead for POC
- **Future-Ready**: Architecture supports adding Kafka consumer as another EventSource implementation if needed

**Trade-offs**:
- **Pros**: No external broker dependency, easy local development, supports both real and mock scenarios, maintains extensibility
- **Cons**: Not a true event streaming architecture, may need Kafka for high-volume production scenarios

**Alternatives Considered**:
- Apache Kafka as primary event source (rejected due to infrastructure overhead for POC)
- Direct REST API calls without abstraction (rejected due to tight coupling and lack of extensibility)

---

## Decision 3: Strategy Pattern for Notification Channels and Event Sources

**Status**: Accepted

**Context**: System must support multiple notification channels (Email, Slack) with easy addition of future channels (Teams, SMS, etc.). Similarly, event sources should be extensible.

**Decision**: Apply Strategy Pattern for both `NotificationChannel` interface and `EventSource` abstract class to guarantee extensibility.

**Rationale**:
- **Open/Closed Principle**: New channels/sources can be added without modifying existing code
- **Clean Separation**: Each implementation is self-contained and independently testable
- **Business Logic Clarity**: Core processing logic remains focused on orchestration, not channel/source specifics
- **Future-Proof**: Adding Teams, SMS, Discord, or Kafka requires only new implementations

**Trade-offs**:
- **Pros**: Highly extensible, easy testing, clear separation of concerns, maintainable codebase
- **Cons**: Slight increase in class count, requires understanding of Strategy Pattern

**Alternatives Considered**:
- If/else or switch statements in service classes (rejected due to violation of Open/Closed Principle)
- Factory Pattern alone (rejected as Strategy better captures the interchangeable algorithm nature)

---

## Decision 4: Admin API Instead of Custom Frontend UI

**Status**: Accepted

**Context**: Need administrative capabilities for monitoring logs and managing rules within the project timeframe.

**Decision**: Implement REST-based Admin API for administrative functions instead of building a custom frontend UI.

**Rationale**:
- **Backend Focus**: Prioritizes backend engineering within the timeframe
- **Tool Flexibility**: Admins can use curl, Postman, or any HTTP client to interact with the system
- **API-First**: Provides foundation for future frontend development if needed
- **Faster Delivery**: Eliminates frontend development effort and complexity

**Trade-offs**:
- **Pros**: Faster delivery, API-first approach, flexible client options, reduced development scope
- **Cons**: Less user-friendly for non-technical admins, requires API knowledge

**Alternatives Considered**:
- Custom React/Angular frontend (rejected due to time constraints and backend focus)
- Spring Boot Admin (rejected as too heavyweight for specific use case)
- Swagger UI integration (accepted as complementary to Admin API for documentation)

---

## Decision 5: Automated Data Seeding on Startup

**Status**: Accepted

**Context**: Demo/POC needs immediate availability of test data (users, alert rules) without manual database setup.

**Decision**: Implement automated data seeding via Spring Boot `@PostConstruct` or `CommandLineRunner` to populate H2 database with sample users and alert rules on application startup.

**Rationale**:
- **Immediate Usability**: System is ready for demo immediately after startup
- **Consistency**: Ensures same test data across different environments
- **Development Efficiency**: No manual database setup required for developers
- **Reset Capability**: Easy to reset state by restarting application

**Trade-offs**:
- **Pros**: Zero manual setup, consistent demo experience, quick development iteration
- **Cons**: Not suitable for production (would use proper migration scripts)

**Alternatives Considered**:
- Manual SQL scripts (rejected due to manual effort)
- Flyway/Liquibase migrations (overkill for embedded H2 in POC, but good for future production migration)

---

## Decision 6: Refactored Event Import to Push-Based Processing and Fixed Entity Naming

**Status**: Accepted

**Context**: Initial AI-generated architecture used a pull-based `List<Event> importEvents()` polling method for EventSource, which was challenged as not aligned with event-driven design. Additionally, entity field naming conflict existed where `NotificationChannel` was used both as a strategy interface name and as an enum type in domain entities.

**Decision**: Refactored EventSource from pull-based polling to push-based event-driven mechanism where implementations receive/generate events and call `EventProcessorService.processEvent(Event event)` directly. Fixed entity naming conflict by renaming the enum type from `NotificationChannel` to `ChannelType` in AlertRule and NotificationLog entities.

**Rationale**:
- **Event-Driven Alignment**: Push-based mechanism better aligns with real-time event processing requirements and event-driven architecture principles
- **Decoupling**: EventSources are independent and can push events as they arrive (webhooks, scheduled generation, etc.) without polling overhead
- **Naming Clarity**: Separating `ChannelType` enum (data model) from `NotificationChannel` interface (strategy pattern) eliminates confusion and maintains clean separation of concerns
- **Hallucination Correction**: Addresses initial AI-generated design that didn't fully align with event-driven architecture best practices

**Trade-offs**:
- **Pros**: More natural event-driven flow, better real-time responsiveness, clearer naming conventions, eliminates polling overhead
- **Cons**: Slightly more complex coordination between EventSources and Processor (requires direct method calls)

**Alternatives Considered**:
- Keep pull-based polling (rejected as not aligned with event-driven architecture)
- Use message queue/buffer (rejected as adds complexity for POC, push-based direct call is sufficient)
- Keep naming conflict (rejected as creates confusion between data model and strategy pattern)

---

## Decision 7: Manual JPQL Query Refactoring and Code Review

**Status**: Accepted

**Context**: The generated JPQL query in AlertRuleRepository attempted unsupported direct enum operations (using `<=` comparison on enums), leading to parsing failures on startup. Additionally, auto-generated code required manual code review to maintain quality standards.

**Decision**: Manual code review and refactoring required on the JPQL query to use type-safe logical OR/IN checks with fully qualified package paths for EventSeverity. Refused unnecessary entity attribute noise and kept repository interfaces clean. Also updated dependency from `liquibase-core` to `spring-boot-starter-liquibase` for better Spring Boot integration, and adjusted H2 database URL to prevent premature connection closure.

**Rationale**:
- **Type Safety**: JPQL does not support direct enum comparison operators like `<=`, requiring explicit logical OR/IN conditions for proper enum ordinal comparison
- **Package Qualification**: Fully qualified enum paths prevent ambiguity and ensure proper JPQL parsing
- **Clean Interfaces**: Repository interfaces should remain focused on data access without unnecessary complexity
- **Dependency Management**: Spring Boot starter provides better auto-configuration and integration than raw liquibase-core
- **Database Stability**: H2 connection settings prevent premature closure during development/testing

**Trade-offs**:
- **Pros**: Stable startup with clean logic, properly parsed queries, better Spring Boot integration, improved database connection handling
- **Cons**: More verbose JPQL query syntax, manual intervention required for AI-generated code

**Alternatives Considered**:
- Keep enum comparison operator (rejected due to JPQL parsing failures)
- Use native SQL query (rejected as loses JPA portability benefits)
- Keep liquibase-core dependency (rejected in favor of Spring Boot starter for better integration)

---

## Decision 8: Notification Channel Selection Strategy & Fallback Logic

**Status**: Accepted

**Context**: Users need notifications delivered through their preferred communication channels without hardcoding channel selection in the main processing flow.

**Decision**: Implement separate notification channel handlers (SlackNotificationServiceImpl and EmailNotificationServiceImpl) using the NotificationChannel strategy pattern interface, replacing the current generic NotificationServiceImpl. The system will evaluate channel availability: Slack is checked first as the primary channel. If configured/available for the user, Slack is used; otherwise, the system falls back to Email as the default channel.

**Rationale**:
- **Decoupling**: Separate channel handlers prevent hardcoded channel logic in the main processing flow
- **Flexibility**: Strategy pattern allows easy addition of new channels (Teams, SMS, etc.) without modifying core logic
- **User Preference**: Respects user's preferred channel while ensuring delivery via fallback
- **Future-Proof**: Foundation for configurable priority lists or multi-channel broadcast sending in future iterations

**Trade-offs**:
- **Pros**: Flexible, decoupled notification channel handling with clear fallback logic; extensible for future channels
- **Cons**: Slightly more complex initial implementation; requires channel availability checking logic

**Alternatives Considered**:
- Hardcoded channel selection in processing flow (rejected due to tight coupling and lack of flexibility)
- Single generic notification service (rejected as doesn't support channel-specific logic or fallback)
- Random channel selection (rejected as doesn't respect user preferences or reliability requirements)

---

## Decision 9: JPQL Query Fix and Channel Selection Logic Refactoring

**Status**: Accepted

**Context**: The initial implementation had two issues: (1) JPQL query used IN clause with enum values causing Hibernate ValueMapping exception, and (2) channel selection logic incorrectly ignored the rule's configured channel preference, always checking user's Slack availability first instead of respecting the AlertRule's channel setting.

**Decision**: Fixed JPQL query by replacing IN clause with explicit equality/inequality checks (`:severity != INFO` instead of `IN (WARNING, CRITICAL)`). Refactored channel selection logic to first inspect `rule.getChannel()` value: if SLACK, check user's Slack webhook availability and fallback to Email if unavailable; if EMAIL or any other value, use Email directly. This ensures the AlertRule's channel preference is respected while maintaining fallback capability.

**Rationale**:
- **JPQL Compatibility**: Hibernate/JPQL has limited support for IN clauses with enum literals, explicit equality checks are more reliable
- **Rule-Based Channel Selection**: AlertRule defines the intended channel per user/category/severity combination, which should be the primary decision factor
- **Fallback Safety**: When Slack is configured but unavailable (missing webhook), fallback to Email ensures notification delivery
- **Workflow Correction**: Addresses confusion in initial implementation that bypassed rule-based channel preferences

**Trade-offs**:
- **Pros**: Respects AlertRule channel preferences, maintains fallback safety, fixes Hibernate parsing issues, clearer intent
- **Cons**: Slightly more verbose JPQL query, additional conditional logic in processing

**Alternatives Considered**:
- Keep IN clause with enums (rejected due to Hibernate ValueMapping exception)
- Ignore rule channel and always check user availability (rejected as bypasses AlertRule intent)
- Remove fallback entirely (rejected as reduces notification reliability)

---

## Decision 10: Hibernate SQM ConversionException Fix via Query Simplification

**Status**: Accepted

**Context**: Even after replacing IN clause with explicit equality checks, the JPQL query still caused Hibernate SQM (Semantic Query Model) ConversionException due to complex enum parameter evaluation in the WHERE clause. Hibernate struggled with standalone enum parameter comparisons in the query context.

**Decision**: Simplified AlertRuleRepository query to category-only (`findEnabledRulesByCategory`) to avoid any enum parameter evaluation in JPQL. Moved severity filtering logic to Java code in EventProcessingServiceImpl using ordinal comparison (`rule.getMinSeverity().ordinal() <= savedEvent.getSeverity().ordinal()`). This leverages Java's reliable enum ordinal comparison (INFO=0, WARNING=1, CRITICAL=2) while keeping the query simple and Hibernate-compatible.

**Rationale**:
- **Hibernate Compatibility**: Simple category-only query eliminates complex enum parameter evaluation that causes SQM ConversionException
- **Java Reliability**: Ordinal comparison in Java is straightforward and reliable for enum severity hierarchy
- **Performance Trade-off**: Fetching more rules (category-only) and filtering in memory is acceptable for POC scale
- **Maintainability**: Simpler JPQL query is easier to understand and less prone to Hibernate version issues

**Trade-offs**:
- **Pros**: Eliminates Hibernate SQM exceptions, simpler query, reliable Java-based filtering, easier to maintain
- **Cons**: Slightly less efficient (fetches more rules, filters in memory), performance impact negligible for POC scale

**Alternatives Considered**:
- Keep complex JPQL with enum comparisons (rejected due to persistent Hibernate SQM ConversionException)
- Use native SQL query (rejected as loses JPA portability benefits)
- Add custom Hibernate dialect (rejected as over-engineering for POC)
