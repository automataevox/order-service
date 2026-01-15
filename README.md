# Order Management Microservice

## Overview

This project is a Spring Boot–based Order Management microservice designed as a **backend-focused mini project** for a Java backend developer interview.

The goal is **not** to build a full production system, but to demonstrate:

* clean backend architecture
* correct separation of concerns
* meaningful business logic
* state-driven workflows
* readiness for production environments

The service manages customer orders, their items, and the order lifecycle from creation to shipment.

---

## Scope & Non‑Goals

### In Scope

* RESTful API for order management
* Order lifecycle with explicit state transitions
* Business rule enforcement
* Transactional consistency
* Structured error handling
* In-memory database for fast local development

### Explicitly Out of Scope

* Authentication / authorization
* Frontend
* External integrations (payment gateways, message brokers)
* Distributed systems concerns (sagas, retries, etc.)

These concerns are intentionally excluded to keep the focus on **backend design and clarity**.

---

## Tech Stack

* **Java 21**
* **Spring Boot**
* Spring Web
* Spring Data JPA
* **H2 (in‑memory)** for development and tests
* Maven
* JUnit 5

H2 is used as a development database. The application is designed so it can be switched to PostgreSQL or MySQL with minimal configuration changes.

---

## Architecture

The project follows a layered architecture with strict responsibility boundaries:

```
controller  → HTTP layer, DTOs, status codes
service     → business logic, transactions
repository  → persistence (JPA)
domain      → entities & enums
dto         → request / response objects
event       → domain events
exception   → custom exceptions + handler
```

### Design Principles

* Controllers contain **no business logic**
* All state changes happen in the service layer
* Domain state transitions are explicit and validated
* Errors are never silently ignored

---

## Domain Model

### Order

* `id : UUID`
* `customerEmail : String`
* `status : OrderStatus`
* `totalAmount : BigDecimal`
* `createdAt : LocalDateTime`

### OrderItem

* `id : UUID`
* `order : Order`
* `productName : String`
* `price : BigDecimal`
* `quantity : int`

### OrderStatus

* `PENDING`
* `PAID`
* `SHIPPED`
* `CANCELLED`

The order status represents a **business state machine**, not just a field.

---

## Order Lifecycle & Business Rules

Allowed transitions:

```
PENDING → PAID → SHIPPED
PENDING → CANCELLED
PAID    → CANCELLED
```

Business rules:

* A paid order cannot be paid again
* An unpaid order cannot be shipped
* A shipped order cannot change state
* A cancelled order stays cancelled (idempotent)

Violations result in:

* a custom domain exception
* a meaningful HTTP error response

This ensures **explicit and predictable behavior**.

---

## API Design

### Endpoints

```
POST /orders                → create order (validated DTO payload)
GET  /orders/{id}           → order detail
GET  /orders                → list orders
POST /orders/{id}/pay       → pay order
POST /orders/{id}/ship      → ship order
POST /orders/{id}/cancel    → cancel order (pending or paid)
```

State‑changing operations are modeled as **commands**, not generic updates.
This makes the API intent explicit and prevents invalid state manipulation.

---

## Events

The service publishes domain events:

* `OrderCreatedEvent`
* `OrderPaidEvent`
* `OrderShippedEvent`

Events are published **after transaction commit** using Spring application events.

In a real production system, these events would typically be sent to a message broker.
Here, they demonstrate **event‑driven design without infrastructure overhead**.

---

## Error Handling

* Custom domain exceptions (e.g. order not found, invalid state transition)
* Centralized exception handling via `@ControllerAdvice`
* Structured error responses
* Meaningful HTTP status codes (400, 404, 409)

No silent failures.

---

## Testing Strategy

Focus is on **business logic**, not HTTP plumbing.

* Unit tests for the service layer (Mockito + AssertJ)
* Controller slice tests with `@WebMvcTest` validating DTOs and HTTP wiring
* Tests for valid and invalid state transitions
* H2 used for fast, deterministic tests

The goal is readable, intention‑revealing tests rather than high coverage numbers.

---

## Why This Design

This project is intentionally small but realistic.

It demonstrates:

* understanding of domain‑driven backend design
* ability to model stateful business processes
* awareness of production concerns
* clean, maintainable code structure

The design favors **clarity and correctness** over feature count.

---

## How to Run

```
mvn spring-boot:run
```

The application starts with an in‑memory H2 database and requires no additional infrastructure.

---

## Possible Extensions

Not implemented, but intentionally enabled by the design:

* database switch to PostgreSQL/MySQL
* messaging integration (Kafka, RabbitMQ)
* order cancellation flow
* idempotent payment handling

---

## Author Note

This project is part of a personal portfolio and interview preparation.
It reflects how I approach backend system design: pragmatic, explicit, and production‑aware.
