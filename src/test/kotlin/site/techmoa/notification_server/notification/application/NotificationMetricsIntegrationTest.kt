package site.techmoa.notification_server.notification.application

import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import site.techmoa.notification_server.notification.domain.DeliveryResult
import site.techmoa.notification_server.notification.domain.ConsumedEventMetadata
import site.techmoa.notification_server.notification.domain.FailureType
import site.techmoa.notification_server.notification.domain.samplePayload
import site.techmoa.notification_server.notification.infrastructure.DiscordWebhookPayload
import site.techmoa.notification_server.notification.infrastructure.DiscordWebhookPayloadMapper
import site.techmoa.notification_server.notification.infrastructure.FailureRecorder
import site.techmoa.notification_server.notification.infrastructure.MetricsRecorder
import site.techmoa.notification_server.notification.infrastructure.WebhookSender
import site.techmoa.notification_server.notification.domain.FailedNotification
import site.techmoa.notification_server.support.ClockProvider
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationMetricsIntegrationTest {
    @Test
    fun `success and failure processing expose required counters`() {
        val registry = SimpleMeterRegistry()
        val metrics = MetricsRecorder(registry)
        val failureRecorder = object : FailureRecorder {
            override fun publish(failedNotification: FailedNotification) = Unit
        }

        service(DeliveryResult.Success(200), metrics, failureRecorder).deliver(samplePayload(), sampleMetadata())
        service(
            DeliveryResult.Failure(500, "Unexpected webhook response status: 500", FailureType.NON_200_RESPONSE),
            metrics,
            failureRecorder,
        ).deliver(samplePayload(), sampleMetadata())

        assertEquals(2.0, registry.find("notifications.consumed").counters().sumOf { it.count() })
        assertEquals(1.0, registry.find("notifications.webhook.succeeded").counters().sumOf { it.count() })
        assertEquals(1.0, registry.find("notifications.webhook.failed").counters().sumOf { it.count() })
        assertEquals(1.0, registry.find("notifications.failure.recorded").counters().sumOf { it.count() })
    }

    private fun service(
        result: DeliveryResult,
        metrics: MetricsRecorder,
        failureRecorder: FailureRecorder,
    ) = NotificationDeliveryService(
        mapper = DiscordWebhookPayloadMapper(),
        webhookClient = object : WebhookSender {
            override fun send(webhookUrl: String, payload: DiscordWebhookPayload) = result
        },
        failurePublisher = failureRecorder,
        metricsRecorder = metrics,
        clockProvider = ClockProvider(Clock.fixed(Instant.parse("2026-04-28T00:00:00Z"), ZoneOffset.UTC)),
    )

    private fun sampleMetadata() = ConsumedEventMetadata(topic = "events", partition = 1, offset = 10)
}
