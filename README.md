# Traced

A span ingestion server built in Java / Spring Boot.

It receives batches of spans (even out of order), assembles them into traces, applies a rolling time window, and serves the results to a dashboard.

## Features
- Out-of-order span assembly
- Rolling time-window eviction
- Concurrent-safe in-memory storage
- REST API matching the Traced contract
- Unit + integration tests

## Tech
- Java 21
- Spring Boot 4
- In-memory `ConcurrentHashMap` + scheduled eviction

## Run
```bash
./mvnw spring-boot:run
