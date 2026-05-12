# Event-Driven Kafka Patterns

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.x-purple?style=for-the-badge&logo=kotlin)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.x-brightgreen?style=for-the-badge&logo=springboot)
![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-3.x-black?style=for-the-badge&logo=apachekafka)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

A Kotlin + Spring Boot application demonstrating **event-driven architecture patterns** with Apache Kafka:
- **Outbox Pattern** — solves the dual-write problem
- **Domain Events** — decouple domain logic from side effects

---

## The Dual-Write Problem

In microservices, you often need to:
1. Save data to your database
2. Publish an event to a message broker (Kafka)

**The problem:** if you do both independently, one can succeed while the other fails — leaving your system in an inconsistent state.

```
  ❌ Naive approach (dual-write problem):
  ┌─────────────┐     ┌──────────┐      ┌───────────┐
  │ OrderService │────▶│ Database │  OK  │           │
  │             │     └──────────┘      │   Kafka   │
  │             │────────────────────▶  │  (FAIL?)  │
  └─────────────┘                       └───────────┘
  Database saved, but Kafka publish failed → inconsistency!
```

---

## The Outbox Pattern

The Outbox Pattern guarantees **at-least-once delivery** by treating the outbox table as part of the same transaction as your business data.

```
  ✅ Outbox Pattern (transactional guarantee):

  ┌────────────────────────────────────────────────────────┐
  │                   DATABASE TRANSACTION                 │
  │                                                        │
  │   ┌──────────────┐         ┌────────────────────────┐ │
  │   │ orders table │         │  outbox_events table   │ │
  │   │              │         │                        │ │
  │   │  ORD-001     │  SAVE   │  {orderId: ORD-001,    │ │
  │   │  PENDING     │◀───────▶│   event: ORDER_CREATED │ │
  │   │              │         │   status: PENDING}     │ │
  │   └──────────────┘         └────────────────────────┘ │
  └────────────────────────────────────────────────────────┘
              │
              │ @Scheduled poller (separate process)
              ▼
       ┌─────────────┐         ┌───────────────────────────┐
       │  OutboxPoll │────────▶│    Apache Kafka            │
       │  (every 5s) │  publish│  topic: order-events       │
       └─────────────┘         └───────────────────────────┘
              │
              │ Mark as PUBLISHED
              ▼
       ┌──────────────────┐
       │ outbox_events    │
       │ status: PUBLISHED│
       └──────────────────┘
```

### Key Benefits

- **Atomicity**: Order save + outbox write happen in a single DB transaction
- **Reliability**: If Kafka is down, events stay in the outbox and are retried
- **Decoupling**: Producers don't need to know about consumers

---

## Architecture Overview

```
  HTTP Request
      │
      ▼
  OrderController (REST)
      │
      ▼
  OrderService
      ├── saves Order to DB
      └── publishes OrderCreatedEvent (Spring ApplicationEvent)
              │
              ▼
      OutboxEventListener (@TransactionalEventListener)
              └── saves OutboxEvent to DB (same transaction)
                          │
                          ▼ (every 5 seconds)
                  OutboxPublisher (@Scheduled)
                          ├── reads PENDING outbox events
                          ├── publishes to Kafka topic
                          └── marks events as PUBLISHED
```

---

## Project Structure

```
src/main/kotlin/com/minhieu/eventdriven/
├── EventDrivenApplication.kt
├── outbox/
│   ├── OutboxEvent.kt              # JPA entity for outbox table
│   ├── OutboxRepository.kt         # Spring Data repository
│   ├── OutboxEventListener.kt      # Saves domain events to outbox (transactional)
│   └── OutboxPublisher.kt          # Polls outbox and publishes to Kafka
├── order/
│   ├── Order.kt                    # Order JPA entity
│   ├── OrderCreatedEvent.kt        # Domain event
│   ├── OrderService.kt             # Business logic + event publishing
│   └── OrderController.kt          # REST endpoint
└── kafka/
    ├── KafkaProducerConfig.kt      # Kafka producer configuration
    └── KafkaConsumerConfig.kt      # Kafka consumer configuration
```

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker + Docker Compose

### 1. Start Kafka with Docker Compose

```bash
docker-compose up -d
```

This starts:
- **Zookeeper** on port 2181
- **Kafka** on port 9092

### 2. Run the Application

```bash
mvn spring-boot:run
```

### 3. Create an Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "productName": "MacBook Pro",
    "quantity": 1,
    "unitPrice": 2499.99
  }'
```

### 4. Observe the Outbox Flow

Watch the application logs to see:
1. Order saved to DB
2. `OrderCreatedEvent` published as Spring application event
3. `OutboxEventListener` saves event to `outbox_events` table
4. `OutboxPublisher` (every 5s) picks up pending events and sends to Kafka
5. Consumer receives and logs the message

### 5. Stop Kafka

```bash
docker-compose down
```

---

## H2 Console (dev mode)

`http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:eventdb`
- Username: `sa`, Password: (empty)

---

## Author

**Minh Hieu Nguyen**
- GitHub: [@MinhHieuNguyen0210](https://github.com/MinhHieuNguyen0210)
