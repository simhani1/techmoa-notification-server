# Quickstart: TechMoa Webhook Notification Server

## Prerequisites

- JDK 21
- Gradle wrapper from this repository
- A local Kafka-compatible broker for integration testing
- A local webhook stub that can return HTTP 200, non-200, timeout, and connection failure scenarios

## Environment

Create `.env` from `.env.example` and adjust values for local infrastructure.

```bash
cp .env.example .env
```

Required variables:

- `SPRING_PROFILES_ACTIVE`
- `KAFKA_BOOTSTRAP_SERVERS`
- `NOTIFICATION_EVENT_TOPIC`
- `FAILED_NOTIFICATION_TOPIC`
- `WEBHOOK_REQUEST_TIMEOUT_MS`
- `LOG_LEVEL`

`.env` is intentionally ignored by git. Commit changes to `.env.example` when the required variable list changes.

The implementation should import `.env` from Spring configuration with an optional file import so a missing local `.env` does not prevent tests from using explicit environment values.

## Run

```bash
./gradlew bootRun
```

## Test

```bash
./gradlew test
```

Last verified locally on 2026-04-28:

```text
./gradlew test
BUILD SUCCESSFUL
```

## Manual Verification Flow

1. Start Kafka and the webhook stub.
2. Configure `.env` with local topic names and timeout.
3. Publish a valid `OutboxPayload` matching `contracts/notification-event.schema.json`.
4. Configure webhook stub to return HTTP 200 OK.
5. Verify the event is counted as consumed and the delivery is counted as succeeded.
6. Configure webhook stub to return HTTP 500.
7. Publish another valid event.
8. Verify a `FailedNotification` matching `contracts/failed-notification.schema.json` is recorded.
9. Configure webhook stub to delay beyond `WEBHOOK_REQUEST_TIMEOUT_MS`.
10. Verify timeout failure is recorded and processing does not wait indefinitely.
