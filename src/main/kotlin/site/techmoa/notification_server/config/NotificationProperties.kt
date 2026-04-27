package site.techmoa.notification_server.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "notification")
data class NotificationProperties(
    val eventTopic: String,
    val failedTopic: String,
    val consumerGroup: String,
    val webhookRequestTimeoutMs: Long,
)
