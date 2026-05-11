# 📚 Async Processing System - Concurrency-Focused Backend Service

## 📌 Introduction
This project simulates a backend system that processes incoming requests asynchronously using a producer-consumer model.

It demonstrates usage practical usage of Java concurrency primitives and common backend processing patterns.

- ExecutorService
- BlockingQueue
- CompletableFuture
- Concurrent collections

***

## ⚙ Core Features
- Asynchronous task production and processing
- Multi-threaded workers execution
- Queue-based task distribution
- Async processing pipeline using CompletableFuture
- Thread-safe caching layer
- Event-driven notifications (async event dispatching)
- Graceful shutdown off executors

***

## 🧱 Architecture
The system is composed of the following components:
- **Producer** - generates tasks and submit them to the queue
- **Task Queue** - thread-safe buffer between producer and workers
- **Workers** - consume tasks and delegate processing
- **Processing Service** - async task processing pipeline
- **Cache Layer** - stores processed results
- **Event Manager** - dispatches system events asynchronously
- **Executor Manager** - manages lifecycle of thread pools 

***

## 🧰 Technologies Used
- Java 17+
- ExecutorService(Thread Pools)
- Blocking Queue(ArrayBlockingQueue)
- CompletableFuture
- ConcurrentHashMap
- Java Concurrency API 

***

## 🔄 Execution Flow
1. System starts and initializes executors
2. Producer generates tasks
3. Tasks are placed into blocking queue
4. Workers consume tasks from queue
5. Tasks are processed asynchronously
6. Results are cached
7. Events are published during lifecycle stages
8. System performs graceful shutdown

***

## 🧵 Concurrency Model
- Producer-Consumer pattern
- Fixed thread pools for workers and processing
- Non-blocking async pipeline inside processing layer
- Thread-safe shared cache

## 📊Architecture Diagram
<br>

![Architecture](Async%20Processing%20Diagram.png)

