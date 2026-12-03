# GenAI Product Advisor

> **Status: work in progress.** The order flow and basic recommendations work locally; concurrency testing and reliability improvements are pending.

A retail backend with separate order, inventory and billing services that communicate through Kafka,
plus natural-language product recommendations.

**Tech stack:** Java 17, Spring Boot 3, PostgreSQL, Kafka, Ollama (Llama 3.2), Docker Compose

## Architecture

```mermaid
flowchart LR
  Client -->|POST /orders| O[order-service :8081]
  O -->|order.created| I[inventory-service :8082]
  I -->|inventory.reserved| B[billing-service :8083]
  I -->|reserved / rejected| O
  Client -->|GET /recommendations| I
  I --> L[Ollama LLM]
```

Each service has its own PostgreSQL database.

## What works today

- Placing an order reserves stock, confirms the order and creates an invoice
- Natural-language product recommendations through a local Llama 3.2 model
- CI builds all services and runs unit tests for the stock reservation logic

## Design notes

- **Optimistic locking:** `Product` has a `@Version` column, so concurrent updates cannot silently overwrite stock.
- **Duplicate messages:** inventory records each processed order; billing allows one invoice per order.
- **Recommendations:** currently live in inventory-service because it owns the product catalogue.
- **Known limitation:** the model can add claims that are not in the product descriptions.

## Run locally

Needs JDK 17+, Maven, Docker and [Ollama](https://ollama.com).

If a local PostgreSQL is already using port 5432, stop it first.

```bash
docker compose up -d
ollama pull llama3.2
mvn clean package

# each in its own terminal
java -jar order-service/target/order-service-0.1.0-SNAPSHOT.jar
java -jar inventory-service/target/inventory-service-0.1.0-SNAPSHOT.jar
java -jar billing-service/target/billing-service-0.1.0-SNAPSHOT.jar
```

## Try it

```bash
curl -X POST localhost:8081/orders -H "Content-Type: application/json" -d '{"productId":1,"quantity":2}'
curl localhost:8081/orders/1
curl localhost:8082/products
curl localhost:8083/invoices
curl "localhost:8082/recommendations?query=something+for+long+coding+sessions"
```

## Roadmap

- [x] Verify the order flow end to end
- [ ] Concurrency test for optimistic locking
- [ ] Retry backoff and dead-letter topics
- [ ] Transactional outbox for reliable event publishing
- [ ] Better recommendations (filtering or vector search instead of sending the whole catalogue)
- [ ] Flyway migrations, API error handling, integration tests with Testcontainers
- [ ] Dockerfiles for the services