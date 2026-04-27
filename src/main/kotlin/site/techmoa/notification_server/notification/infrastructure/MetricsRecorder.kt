package site.techmoa.notification_server.notification.infrastructure

import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component
import site.techmoa.notification_server.notification.domain.FailureType

interface NotificationMetrics {
    fun consumed(webhookUrlHash: String)
    fun webhookSucceeded(webhookUrlHash: String)
    fun webhookFailed(webhookUrlHash: String, failureType: FailureType)
    fun failureRecorded(webhookUrlHash: String, failureType: FailureType)
}

@Component
class MetricsRecorder(
    private val meterRegistry: MeterRegistry,
) : NotificationMetrics {
    override fun consumed(webhookUrlHash: String) {
        meterRegistry.counter("notifications.consumed", "webhookUrlHash", webhookUrlHash).increment()
    }

    override fun webhookSucceeded(webhookUrlHash: String) {
        meterRegistry.counter(
            "notifications.webhook.succeeded",
            "webhookUrlHash",
            webhookUrlHash,
            "result",
            "success",
        ).increment()
    }

    override fun webhookFailed(webhookUrlHash: String, failureType: FailureType) {
        meterRegistry.counter(
            "notifications.webhook.failed",
            "webhookUrlHash",
            webhookUrlHash,
            "result",
            "failure",
            "failureType",
            failureType.name,
        ).increment()
    }

    override fun failureRecorded(webhookUrlHash: String, failureType: FailureType) {
        meterRegistry.counter(
            "notifications.failure.recorded",
            "webhookUrlHash",
            webhookUrlHash,
            "result",
            "failure",
            "failureType",
            failureType.name,
        ).increment()
    }
}
