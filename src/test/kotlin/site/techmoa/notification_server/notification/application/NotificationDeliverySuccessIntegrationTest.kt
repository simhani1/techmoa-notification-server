package site.techmoa.notification_server.notification.application

import site.techmoa.notification_server.notification.domain.ConsumedEventMetadata
import site.techmoa.notification_server.notification.domain.DeliveryResult
import site.techmoa.notification_server.notification.domain.FailedNotification
import site.techmoa.notification_server.notification.domain.FailureType
import site.techmoa.notification_server.notification.domain.OutboxPayload
import site.techmoa.notification_server.notification.domain.samplePayload
import site.techmoa.notification_server.notification.infrastructure.DiscordWebhookPayload
import site.techmoa.notification_server.notification.infrastructure.DiscordWebhookPayloadMapper
import site.techmoa.notification_server.notification.infrastructure.FailureRecorder
import site.techmoa.notification_server.notification.infrastructure.NotificationMetrics
import site.techmoa.notification_server.notification.infrastructure.WebhookSender
import site.techmoa.notification_server.support.ClockProvider
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationDeliverySuccessIntegrationTest {
    @Test
    fun `success path sends webhook and records success metric without failure record`() {
        val webhookSender = RecordingWebhookSender(DeliveryResult.Success(200))
        val failureRecorder = RecordingFailureRecorder()
        val metrics = RecordingMetrics()
        val service = service(webhookSender, failureRecorder, metrics)

        service.deliver(samplePayload(), sampleMetadata())

        assertEquals(1, webhookSender.sent.size)
        assertEquals(0, failureRecorder.records.size)
        assertEquals(1, metrics.consumedCount)
        assertEquals(1, metrics.succeededCount)
    }
}

class FailedNotificationIntegrationTest {
    @Test
    fun `failure path preserves original payload and failure cause`() {
        val failureRecorder = RecordingFailureRecorder()
        val metrics = RecordingMetrics()
        val service = service(
            webhookSender = RecordingWebhookSender(
                DeliveryResult.Failure(500, "Unexpected webhook response status: 500", FailureType.NON_200_RESPONSE),
            ),
            failureRecorder = failureRecorder,
            metrics = metrics,
        )

        service.deliver(samplePayload(), sampleMetadata())

        val failedNotification = failureRecorder.records.single()
        assertEquals(samplePayload(), failedNotification.originalPayload)
        assertEquals(500, failedNotification.failureCause.responseStatusCode)
        assertEquals("events/1/10", failedNotification.failureCause.eventSource)
        assertEquals(1, metrics.failedCount)
        assertEquals(1, metrics.recordedCount)
    }
}

class FailurePublishAckPolicyIntegrationTest {
    @Test
    fun `consumer does not acknowledge input when delivery service throws`() {
        val consumer = OutboxPayloadConsumer(
            object : NotificationDeliveryUseCase {
                override fun deliver(payload: OutboxPayload, metadata: ConsumedEventMetadata) {
                    throw IllegalStateException("failure publish failed")
                }
            },
        )
        val acknowledgment = RecordingAcknowledgment()

        kotlin.test.assertFailsWith<IllegalStateException> {
            consumer.consume(samplePayload(), "events", 1, 10, acknowledgment)
        }

        assertEquals(false, acknowledgment.acknowledged)
    }
}

class NotificationLoggingTest {
    @Test
    fun `delivery service includes traceable fields in failure record used by logs`() {
        val failureRecorder = RecordingFailureRecorder()
        val service = service(
            webhookSender = RecordingWebhookSender(
                DeliveryResult.Failure(null, "timeout", FailureType.TIMEOUT),
            ),
            failureRecorder = failureRecorder,
            metrics = RecordingMetrics(),
        )

        service.deliver(samplePayload(), sampleMetadata())

        val cause = failureRecorder.records.single().failureCause
        assertEquals(1L, cause.articleId)
        assertEquals("events/1/10", cause.eventSource)
        kotlin.test.assertTrue(cause.webhookUrlHash.isNotBlank())
        assertEquals("timeout", cause.errorMessage)
    }
}

private fun service(
    webhookSender: WebhookSender,
    failureRecorder: FailureRecorder,
    metrics: NotificationMetrics,
) = NotificationDeliveryService(
    mapper = DiscordWebhookPayloadMapper(),
    webhookClient = webhookSender,
    failurePublisher = failureRecorder,
    metricsRecorder = metrics,
    clockProvider = ClockProvider(Clock.fixed(Instant.parse("2026-04-28T00:00:00Z"), ZoneOffset.UTC)),
)

private fun sampleMetadata() = ConsumedEventMetadata(topic = "events", partition = 1, offset = 10)

private class RecordingWebhookSender(
    private val result: DeliveryResult,
) : WebhookSender {
    val sent = mutableListOf<Pair<String, DiscordWebhookPayload>>()

    override fun send(webhookUrl: String, payload: DiscordWebhookPayload): DeliveryResult {
        sent += webhookUrl to payload
        return result
    }
}

private class RecordingFailureRecorder : FailureRecorder {
    val records = mutableListOf<FailedNotification>()

    override fun publish(failedNotification: FailedNotification) {
        records += failedNotification
    }
}

private class RecordingMetrics : NotificationMetrics {
    var consumedCount = 0
    var succeededCount = 0
    var failedCount = 0
    var recordedCount = 0

    override fun consumed(webhookUrlHash: String) {
        consumedCount++
    }

    override fun webhookSucceeded(webhookUrlHash: String) {
        succeededCount++
    }

    override fun webhookFailed(webhookUrlHash: String, failureType: FailureType) {
        failedCount++
    }

    override fun failureRecorded(webhookUrlHash: String, failureType: FailureType) {
        recordedCount++
    }
}
