# Plan of Attack for Event Alert System

## 1. Overview & Problem

The goal is to design and implement an extensible alert notification system based on the followings:

"We want users to be able to set up alerts so they get notified when
something important happens in the world — like breaking news, market
movements, natural disasters, that kind of thing. Should work for both email
and Slack. Make it flexible enough that we can add more channels later.
We need an admin view too."

Since the input briuef lacks technical specs, data sources, this project focuses on architectural clarity, extensibility, as a POC, demo.

## 2. Scope

1. **Event import**: Events will arrive to the system via a **REST API** and an internal **Scheduled Event Generator (Mock Producer)** to simulate real-world streaming data like KAFKA.
2. **Rules**: Users can define rules matching event categories (`NEWS`, `MARKET`, `DISASTER`) and severity (`INFO`, `WARNING`, `CRITICAL`).
3. **Notifications**: Notifications will be sent by a mock Email and Slack implementations (mock/console log services with simulated latency and failure handling as demonstration).
4. **Admin View**: Implemented as a clean **Admin REST API** allowing system monitoring and rule management.

## 3. Targeted Deliverables

1. `PLAN_OF_ATTACK.md`: Initial strategic vision and roadmap (this document).
2. `ARCHITECTURE.md`: Technical design.
3. `DECISION_LOG.md`: Log of the architecture choices and challenged AI hallucinations.
4. `PROMPT_HISTORY.md`: The whole prompt history.
5. **Application Code**: the implementation with Java 25 & Spring Boot 4.1.1