# Research: TechMoa Webhook Notification Server

## Decision: Use Spring Kafka for notification event consumption

**Rationale**: The existing Gradle build already includes `spring-boot-starter-kafka` and `spring-boot-starter-kafka-test`. Kafka supports durable event consumption, offset tracking, and future consumer group based duplicate reduction without adding new infrastructure concepts to the project.

**Alternatives considered**:
- HTTP pull/push API: simpler for a demo, but does not match the need to consume already-published events or preserve event position.
- In-memory queue: not durable and cannot satisfy failure analysis or replay-oriented operations.

## Decision: Use a durable failure topic as the default MVP failure target

**Rationale**: The MVP must preserve original notification data and failure cause for later processing, but must not implement retry or a management UI. A failure topic keeps the output append-only, inspectable, and compatible with future retry workers.

**Alternatives considered**:
- Relational database table: strong querying, but adds persistence setup and schema management before the MVP needs operator workflows.
- Logs only: insufficient because failed notifications must remain available for later reprocessing.
- Immediate retry queue: conflicts with the explicit no-retry MVP scope.

## Decision: Treat exactly HTTP 200 OK as successful delivery

**Rationale**: The feature clarification explicitly keeps this stricter success policy. It makes result classification deterministic and testable.

**Alternatives considered**:
- Any 2xx status: more common HTTP convention, but contradicts the clarified project policy.
- Discord-specific accepted statuses: potentially more accurate to Discord behavior, but less aligned with the requested MVP contract.

## Decision: Use one outbound webhook attempt with a configurable timeout

**Rationale**: The server must not retry failed notifications and must not wait indefinitely on slow webhook receivers. A single attempt plus timeout provides predictable processing and clear failure records.

**Alternatives considered**:
- Automatic retry with backoff: explicitly out of MVP scope.
- No timeout: violates the requirement that slow webhook responses must not block indefinitely.

## Decision: Manage local runtime configuration with `.env` and commit `.env.example`

**Rationale**: The user requested `.env` based environment management. `.env.example` makes required variables reproducible without committing secrets or local endpoints. Spring Boot can load the local file by adding an optional config import such as `optional:file:.env[.properties]` in `application.yaml`, avoiding an extra dotenv dependency.

**Alternatives considered**:
- Only `application.yaml`: easier in Spring, but can accidentally mix local secrets into tracked files.
- Dotenv library: workable, but unnecessary when Spring configuration import can parse the `.env` properties format.
- External secret manager: appropriate later, unnecessary for MVP planning.

## Decision: Expose operations through metrics and structured logs

**Rationale**: The MVP needs counts for consumed, succeeded, failed, and failure-recorded notifications plus logs containing notification id, webhook id, event source position, response status, and error message. Spring Boot Actuator metrics and structured logs satisfy this without requiring a UI, with dependency versions managed by the existing Spring Boot Gradle plugin.

**Alternatives considered**:
- Admin page: explicitly out of scope.
- Database-only audit: useful later, but not needed to meet MVP observability.

## Decision: Test with Spring Kafka Test and local webhook stubs

**Rationale**: The Gradle build already includes Spring Kafka Test and WebMVC Test support. Contract/integration tests can verify Kafka consumption, HTTP 200 success, non-200 failure, network error, timeout, failure publishing, and metric/log recording.

**Alternatives considered**:
- Manual webhook testing only: not reproducible enough for the constitution.
- Full external Discord tests: brittle, network-dependent, and unsuitable for regular local verification.
