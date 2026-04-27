# Implementation Plan: TechMoa Webhook Notification Server

**Branch**: `001-webhook-notification-server` | **Date**: 2026-04-28 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-webhook-notification-server/spec.md`

## Summary

Build an independent Kotlin + Spring Boot notification server that consumes TechMoa producer `OutboxPayload` messages, sends Discord Webhook messages to the payload `webhookUrl`, treats only HTTP 200 OK as success, and records failed notifications with the original payload and failure cause. The MVP uses the existing Gradle-defined Kotlin/Spring versions, Spring Kafka for event consumption, Spring WebMVC HTTP client support for webhook delivery, Spring application metrics/logging for operations, and `.env` plus `.env.example` for environment configuration.

## Technical Context

**Language/Version**: Kotlin 2.2.21, Java 21 toolchain  
**Primary Dependencies**: Spring Boot 4.0.6, Spring Kafka, Spring WebMVC, Jackson Kotlin module, Kotlin reflect; planned addition: Spring Boot Actuator for metrics exposure  
**Storage**: Kafka topic for input events; failure target represented as a durable failure topic or storage sink selected during implementation, with Kafka failure topic as the default MVP path  
**Testing**: JUnit 5, kotlin-test-junit5, Spring Kafka Test, Spring WebMVC Test  
**Target Platform**: JVM server application  
**Project Type**: single Spring Boot web/service application  
**Performance Goals**: For normal webhook receivers, begin delivery immediately after `OutboxPayload` consumption and complete success/failure classification within the configured total webhook request timeout  
**Constraints**: Exactly HTTP 200 OK is success; no automatic retry in MVP; `.env` is local-only and ignored by git; `.env.example` documents required variables; `application.yaml` will import `.env` as optional properties; default deployment assumes one application instance; failure-target publish failure must not be acknowledged as a successful input event  
**Scale/Scope**: MVP handles one `OutboxPayload` event stream, Discord Webhook delivery, failure recording, metrics, and structured logs; multi-instance duplicate reduction remains an architecture consideration

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Clarity & Simplicity**: PASS. The design keeps five bounded responsibilities: consume event, build Discord payload, send webhook, record result/failure, expose logs/metrics.
- **Testability**: PASS. Unit tests cover `OutboxPayload` mapping and result classification; integration tests cover Kafka consumption, webhook success/failure, timeout, failure topic publishing, and metrics/log fields.
- **Maintainability**: PASS. Domain models separate original producer payload, consumed event metadata, delivery attempt, failure cause, and failed notification. Adapters isolate Kafka and HTTP details.
- **Performance**: PASS. Webhook timeout is explicit and configurable. The normal path avoids internal retry and performs one outbound webhook attempt per consumed event.
- **Reproducibility**: PASS. Required runtime settings are documented in `.env.example`; `.env` is ignored; tests use controlled Kafka/webhook test fixtures.

## Project Structure

### Documentation (this feature)

```text
specs/001-webhook-notification-server/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── discord-webhook-payload.schema.json
│   ├── failed-notification.schema.json
│   └── notification-event.schema.json
└── checklists/
    └── requirements.md
```

### Source Code (repository root)

```text
src/main/kotlin/site/techmoa/notification_server/
├── NotificationServerApplication.kt
├── config/
│   ├── KafkaConfig.kt
│   ├── NotificationProperties.kt
│   └── WebhookClientConfig.kt
├── notification/
│   ├── application/
│   │   ├── OutboxPayloadConsumer.kt
│   │   └── NotificationDeliveryService.kt
│   ├── domain/
│   │   ├── DeliveryResult.kt
│   │   ├── FailedNotification.kt
│   │   ├── FailureCause.kt
│   │   ├── ConsumedEventMetadata.kt
│   │   └── OutboxPayload.kt
│   └── infrastructure/
│       ├── DiscordWebhookPayloadMapper.kt
│       ├── FailurePublisher.kt
│       ├── MetricsRecorder.kt
│       └── WebhookClient.kt
└── support/
    └── ClockProvider.kt

src/main/resources/
└── application.yaml

src/test/kotlin/site/techmoa/notification_server/
├── notification/
│   ├── application/
│   ├── domain/
│   └── infrastructure/
└── NotificationServerApplicationTests.kt

.env.example
.gitignore
```

**Structure Decision**: Use the existing single-module Spring Boot project. Keep feature code under `notification/` and isolate infrastructure adapters from domain/application logic to preserve testability without adding extra modules.

## Complexity Tracking

No constitution violations.

## Phase 0: Research Summary

See [research.md](./research.md). Decisions resolve event transport, failure target, webhook HTTP semantics, timeout behavior, environment configuration, metrics/logging, and test strategy.

## Phase 1: Design Summary

See [data-model.md](./data-model.md), [contracts/](./contracts/), and [quickstart.md](./quickstart.md). The design defines producer payload/failure payloads, state transitions, local configuration, and verification flow.

## Post-Design Constitution Check

- **Clarity & Simplicity**: PASS. Contracts and data model align with the actual producer `OutboxPayload` and the five bounded responsibilities; no extra notification channels or retry abstractions are introduced.
- **Testability**: PASS. Contracts define the exact producer payload and failure output; quickstart includes local test commands.
- **Maintainability**: PASS. Failure classification is modeled explicitly and keeps HTTP transport details out of domain state.
- **Performance**: PASS. Timeout is environment-configured; no retry loop can block processing indefinitely.
- **Reproducibility**: PASS. `.env.example` documents inputs; `.env` remains untracked; all generated design artifacts live under the feature directory.
