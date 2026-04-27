package site.techmoa.notification_server.notification.domain

import java.time.Instant

data class FailureCause(
    val deliveryKey: String,
    val articleId: Long,
    val webhookUrlHash: String,
    val responseStatusCode: Int?,
    val errorMessage: String,
    val failedAt: Instant,
    val eventSource: String,
)
