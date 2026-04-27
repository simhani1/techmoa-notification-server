# Data Model: TechMoa Webhook Notification Server

## OutboxPayload

Represents the exact message payload produced by the upstream TechMoa producer.
This is the input contract consumed from the notification event topic.

### Fields

- `articleId`: article identifier from the producer.
- `title`: article title used in the webhook message.
- `link`: article URL used as the webhook target content link.
- `pubDate`: article publication timestamp as epoch milliseconds.
- `blogName`: source blog or RSS name displayed in the webhook message.
- `webhookUrl`: target Discord Webhook URL.

### Validation Rules

- `articleId`, `title`, `link`, `pubDate`, `blogName`, and `webhookUrl` are required.
- `articleId` must be positive.
- `title`, `link`, `blogName`, and `webhookUrl` must not be blank.
- `link` and `webhookUrl` must be syntactically valid absolute URLs.
- `pubDate` is interpreted as epoch milliseconds and must be non-negative.

## ConsumedEventMetadata

Represents metadata supplied by the event transport rather than the producer
payload. It is used for duplicate tracking and operator analysis.

### Fields

- `topic`: source topic name.
- `partition`: source partition number when available.
- `offset`: source offset when available.
- `eventSource`: canonical source position string derived from topic, partition, and offset.
- `deliveryKey`: internal deterministic key derived from `articleId` and `webhookUrl`.
- `webhookUrlHash`: non-secret hash of `webhookUrl` for logs and metric tags.

### Validation Rules

- `deliveryKey` must be stable for the same `articleId` and `webhookUrl`.
- `eventSource` is required for Kafka-consumed events and uses the `topic/partition/offset` format.
- Logs and metrics should use `webhookUrlHash` instead of raw webhook URL.

## DiscordWebhookPayload

Represents the outbound message sent to Discord Webhook.

### Fields

- `content`: concise text summary including the article title and source blog.
- `embeds`: optional structured content containing title, article link, blog name, and publication timestamp.

### Validation Rules

- Payload must include enough information for the recipient to identify the article.
- Payload construction must be deterministic from `OutboxPayload`.

## WebhookDeliveryAttempt

Represents one outbound delivery attempt for an outbox payload.

### Fields

- `deliveryKey`
- `articleId`
- `webhookUrlHash`
- `eventSource`
- `attemptedAt`
- `completedAt`
- `responseStatusCode`
- `errorMessage`
- `result`: `SUCCESS` or `FAILURE`

### State Transitions

```text
PENDING -> SUCCESS
PENDING -> FAILURE
```

- `SUCCESS` is allowed only when the webhook response status is exactly `200`.
- `FAILURE` covers any non-200 response, network exception, timeout, or payload/URL error.

## FailureCause

Captures the reason a delivery attempt failed.

### Fields

- `deliveryKey`: internal deterministic key for the original payload.
- `articleId`: article identifier from the producer payload.
- `webhookUrlHash`: non-secret hash of the target webhook URL.
- `responseStatusCode`: HTTP status code when available.
- `errorMessage`: human-readable error details.
- `failedAt`: failure timestamp.
- `eventSource`: source position for operator analysis.

### Validation Rules

- `deliveryKey`, `articleId`, `webhookUrlHash`, `errorMessage`, `failedAt`, and `eventSource` are required.
- `responseStatusCode` may be absent for network exceptions and timeouts.

## FailedNotification

Represents the durable failure record emitted for follow-up processing.

### Fields

- `originalPayload`: full `OutboxPayload`.
- `failureCause`: `FailureCause`.
- `recordedAt`: timestamp when failure was recorded.

### Validation Rules

- Must preserve the original producer payload.
- Must preserve enough failure detail for later analysis and possible reprocessing.
- Must be emitted in the same logical processing flow that detects delivery failure; the implementation may perform the physical write synchronously or asynchronously.

## OperationalMetric

Represents counters used by operators.

### Counters

- `notifications.consumed`
- `notifications.webhook.succeeded`
- `notifications.webhook.failed`
- `notifications.failure.recorded`

### Tags

- `webhookUrlHash`
- `result`
- `failureType` when applicable
