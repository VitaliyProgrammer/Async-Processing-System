# 📚 Async Processing System - Concurrency-Focused Backend Service

## 📌 Introduction
A small backend service that accepts tasks over HTTP, queues them, and processes them asynchronously
using a producer-consumer model - built on plain Java concurrency primitives, without Spring or an ORM.

- ExecutorService
- BlockingQueue
- CompletableFuture
- Concurrent collections
- Plain JDBC (SQLite) for durable state
- A minimal HTTP API on the JDK's built-in `HttpServer`

***

## ⚙ Core Features
- HTTP API to submit tasks and query their status/result
- Multi-threaded workers that run for the lifetime of the service
- Queue-based task distribution
- Async processing pipeline using `CompletableFuture`
- Thread-safe caching layer (in-memory) + durable persistence (SQLite)
- Event-driven notifications (async event dispatching)
- `/health` and `/metrics` endpoints
- Graceful shutdown on SIGTERM/Ctrl+C (executors, HTTP server)
- Externalized configuration (`application.properties`)
- Docker image + `docker-compose.yml`
- CI pipeline (GitHub Actions) running the test suite on every push

***

## 🧱 Architecture
- **HTTP API** - `TaskHandler` / `HealthHandler` / `MetricsHandler` on a JDK `HttpServer`
- **Task Submission Service** - single entry point for new work (used by both the API and the startup demo producer)
- **Task Queue** - thread-safe buffer between submission and workers
- **Workers** - long-running threads that consume tasks and delegate processing
- **Processing Service** - async task processing pipeline (`CompletableFuture`)
- **Cache Layer** - in-memory memoization of already-processed results
- **Task Repository** - SQLite-backed durable status/result store, queried by the API
- **Event Manager** - dispatches system lifecycle events asynchronously, with retry
- **Executor Manager** - owns and gracefully shuts down the thread pools

***

## 🧰 Technologies Used
- Java 17
- `ExecutorService` (thread pools)
- `BlockingQueue` (`ArrayBlockingQueue`)
- `CompletableFuture`
- `ConcurrentHashMap`
- JDK `HttpServer` (no web framework)
- Plain JDBC + SQLite (no ORM)
- Gson for JSON
- JUnit 5 + Mockito
- Docker / docker-compose
- GitHub Actions

***

## 🌐 HTTP API

| Method | Path            | Description                              |
|--------|-----------------|-------------------------------------------|
| POST   | `/tasks`        | Submit a task: `{"payload": "..."}` → `202` with `{"taskId": "..."}` |
| GET    | `/tasks`        | List all tasks                            |
| GET    | `/tasks/{id}`   | Get status/result: `PENDING` / `SUCCESS` / `FAILED` |
| GET    | `/health`       | Liveness check                            |
| GET    | `/metrics`      | Queue depth, processed/failed counters    |

```bash
curl -X POST localhost:8080/tasks -d '{"payload":"hello"}'
curl localhost:8080/tasks/<taskId>
```

***

## 🔄 Execution Flow
1. System starts, initializes executors, the SQLite repository, and worker threads
2. Worker threads start consuming from the task queue and keep running until shutdown
3. A few demo tasks are queued automatically on startup
4. The HTTP API starts accepting `POST /tasks` requests
5. Each task is processed asynchronously (enrich → transform → build result)
6. The result is cached in memory and persisted to SQLite
7. Events are published during lifecycle stages (start, submitted, shutdown)
8. On Ctrl+C / `docker stop`, the service shuts down gracefully

***

## 🧵 Concurrency Model
- Producer-Consumer pattern, fed continuously via HTTP instead of a single batch
- Fixed thread pools for workers and processing (separately sized and configurable)
- Non-blocking async pipeline inside the processing layer
- Thread-safe shared cache
- A dedicated thread pool for HTTP request handling, isolated from processing

***

## ▶️ Running it

**Locally:**
```bash
mvn package
java -jar target/async-processing-system-1.0-SNAPSHOT.jar
```

**With Docker:**
```bash
docker compose up --build
```

Configuration lives in `src/main/resources/application.properties` (queue size, pool sizes, retry
policy, HTTP port, SQLite path, etc.) - no code changes needed to tune it.

***

## 📊 Architecture Diagram
<br>

![Architecture](Async%20Processing%20Diagram.png)
