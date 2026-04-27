package site.techmoa.notification_server.notification.domain

import java.time.Instant

data class FailedNotification(
    val originalPayload: OutboxPayload,
    val failureCause: FailureCause,
    val recordedAt: Instant,
)
