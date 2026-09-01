# Pigge Server

[![Pigge Server CI](https://github.com/nadanaya/pigge_server/actions/workflows/ci.yml/badge.svg)](https://github.com/nadanaya/pigge_server/actions/workflows/ci.yml)

Spring Boot backend for a personal finance app. It stores income and expense transactions, returns balance/history data, and includes AI summary/analysis endpoints.

This repository also includes the native Android client under [`android/`](android/) — the
two are developed together since the client's Retrofit calls map directly to this API.

## Highlights

- Transaction CRUD-style API for income and expense records
- Balance and monthly transaction lookup by user email
- AI summary and expense analysis support through local/Ollama-style clients
- Community posts and comments with dedicated REST endpoints
- User review submission and retrieval
- H2 database for local development
- DTO-based API responses for mobile or web clients
- Service tests for transaction save, user balance, monthly lookup, and AI summary flow

## Tech Stack

| Area | Stack |
| --- | --- |
| Backend | Java 17, Spring Boot |
| Data | Spring Data JPA, H2 |
| API | Spring Web MVC |
| AI Integration | RestTemplate, Retrofit, Jackson |
| Build | Gradle |

## Project Structure

```text
src/main/java/com/example/pigge_server/    # backend (this file's scope below)
  ai/          AI client abstraction
  client/      external AI client implementation
  config/      Jackson and REST configuration
  controller/  REST endpoints
  domain/      JPA entities
  dto/         request and response DTOs
  repository/  Spring Data repositories
  service/     transaction and AI summary services
android/                                    # native Android client, see android/README.md
  app/src/main/java/com/friends/pigge/
    ui/        login, home, add/withdraw, analysis, profile fragments
    network/   Retrofit API calls into this backend
    data/      Room local storage (users, transactions, chat)
    ai/        on-device spending classification and comment generation
```

## Getting Started

```bash
./gradlew bootRun
```

On Windows:

```bash
gradlew.bat bootRun
```

Run tests:

```bash
./gradlew test
```

## API Overview

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/transactions` | Save an income or expense transaction |
| `GET` | `/api/transactions/balance/{userEmail}` | Get total balance |
| `GET` | `/api/transactions/{userEmail}` | Get all transactions for a user |
| `GET` | `/api/transactions/month` | Get monthly transactions |
| `POST` | `/api/community/posts` | Create a community post |
| `GET` | `/api/community/posts` | List community posts |
| `POST` | `/api/community/posts/{postId}/comments` | Add a comment to a post |
| `GET` | `/api/community/posts/{postId}/comments` | List comments for a post |

See `src/main/java/com/example/pigge_server/controller` for the full endpoint list.

## Testing Evidence

`src/test/java/com/example/pigge_server/service/TransactionServiceTest.java` verifies the core backend behavior:

- transaction save and user-specific lookup
- income/expense balance calculation
- selected-month transaction filtering
- monthly AI summary response with a mocked AI client
