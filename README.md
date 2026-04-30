# Betting Settlement Service

Backend service that simulates sports betting event outcome handling and bet settlement triggering via Kafka and RocketMQ.

The service:
- exposes a REST endpoint to publish sports event outcomes to Kafka
- consumes event outcomes from Kafka
- finds bets related to the event
- creates settlement request messages in a transactional outbox
- publishes settlement requests to RocketMQ queue `bet-settlements` using a mocked logging publisher

## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Kafka
- Spring Data JPA
- H2 in-memory database
- Maven
- Docker Compose for Kafka

## Architecture

The project follows a lightweight Hexagonal / Ports & Adapters structure:

```text
api              REST controllers and API DTOs
application      use cases / orchestration services
domain           ports and domain-level enums
infrastructure   Kafka, RocketMQ mock publisher
persistence      JPA entities and repositories
scheduler        scheduled outbox publisher
```

## Main Flow
```text

POST /event-outcomes
        |
        v
EventOutcomeService
        |
        v
Kafka topic: event-outcome-topic
        |
        v
KafkaEventOutcomeConsumer
        |
        v
SettlementTriggerService
        |
        v
outbox_messages table
        |
        v
OutboxPublisherJob
        |
        v
RocketMQ mock publisher -> bet-settlements

```
## How to Run

### Start Kafka:

- docker compose up -d

### Run the application:

    ./mvnw spring-boot:run

The application starts on:

http://localhost:8080

### H2 console:

http://localhost:8080/h2-console

### H2 JDBC URL:

    jdbc:h2:mem:betting-settlement-db

    Username: sa
    Password is empty.

## Manual Test

You can trigger the API using either `curl` or the provided `requests.http` file (supported by IntelliJ and VS Code REST client).

    curl -X POST http://localhost:8080/event-outcomes \
    -H "Content-Type: application/json" \
    -d '{
    "eventId": 1001,
    "eventName": "Real Madrid vs Barca",
    "eventWinnerId": 10
    }'

Expected response:

    {
    "eventId": 1001,
    "status": "PUBLISHED"
    }

Expected logs:

    Created 3 settlement requests for eventId: 1001
    RocketMQ message published for betId: 1
    RocketMQ message published for betId: 2
    RocketMQ message published for betId: 3

## Automated Tests

Run all tests:

    ./mvnw clean test

The test suite covers:

- REST API validation and response contract
- event outcome publishing use case
- Kafka producer interaction
- Kafka consumer acknowledgement behavior
- settlement request creation
- idempotency for duplicate event outcomes
- transactional outbox publishing
- retry and failure handling for outbox messages
- batch-size handling

## Design Decisions

### Transactional Outbox
The service uses an outbox table to avoid losing settlement requests after matching bets.

The flow is:

- find matching bets
- create outbox messages in DB transaction
- scheduled publisher sends pending messages
- mark messages as SENT

### Idempotency

Kafka provides at-least-once delivery, so duplicate event outcome messages are expected.

To avoid duplicate settlement requests, the outbox table has a unique constraint on:

    eventType + aggregateId

For this assignment:

    eventType = BET_SETTLEMENT_REQUESTED
    aggregateId = betId
### Retry Strategy
If publishing to RocketMQ fails, the outbox message remains retryable with backoff.

After several failed attempts, it is marked as FAILED for manual inspection or replay.

### Production Considerations

For a real production betting system, I would add:

- real RocketMQ integration instead of logging mock publisher
- PostgreSQL instead of H2
- batch/page processing for very large events
- SELECT FOR UPDATE SKIP LOCKED or another claiming strategy for outbox processing across multiple app instances
- DLQ for permanently failed messages
- metrics for Kafka lag, outbox pending count, failed messages and publish latency
- structured logging and tracing correlation IDs
- stronger betting domain model with bet status, settlement status, wallet ledger and reconciliation support for result corrections, void bets and re-settlement

### Kafka producer and consumer in one application

For the assignment, REST ingestion and Kafka consumption are packaged in one executable application to keep the solution easy to run.

In production, these responsibilities could be split into separate deployable services.
This would allow independent scaling.

### Service does not directly settle bets

The assignment says that after identifying bets, the service should produce RocketMQ messages so the bet can be settled.
Therefore, this implementation does not update the bet state directly. It creates settlement request messages for downstream processing.