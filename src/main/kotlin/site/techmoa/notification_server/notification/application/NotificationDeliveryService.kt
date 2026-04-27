package site.techmoa.notification_server.notification.application

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import site.techmoa.notification_server.notification.domain.ConsumedEventMetadata
import site.techmoa.notification_server.notification.domain.DeliveryIdentity
import site.techmoa.notification_server.notification.domain.DeliveryResult
import site.techmoa.notification_server.notification.domain.FailedNotification
import site.techmoa.notification_server.notification.domain.FailureCause
import site.techmoa.notification_server.notification.domain.OutboxPayload
import site.techmoa.notification_server.notification.infrastructure.DiscordWebhookPayloadMapper
import site.techmoa.notification_server.notification.infrastructure.FailureRecorder
import site.techmoa.notification_server.notification.infrastructure.NotificationMetrics
import site.techmoa.notification_server.notification.infrastructure.WebhookSender
import site.techmoa.notification_server.support.ClockProvider

interface NotificationDeliveryUseCase {
    fun deliver(payload: OutboxPayload, metadata: ConsumedEventMetadata)
}

@Service
class NotificationDeliveryService(
    private val mapper: DiscordWebhookPayloadMapper,
    private val webhookClient: WebhookSender,
    private val failurePublisher: FailureRecorder,
    private val metricsRecorder: NotificationMetrics,
    private val clockProvider: ClockProvider,
) : NotificationDeliveryUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun deliver(payload: OutboxPayload, metadata: ConsumedEventMetadata) {
        val deliveryKey = DeliveryIdentity.deliveryKey(payload.articleId, payload.webhookUrl)
        val webhookUrlHash = DeliveryIdentity.webhookUrlHash(payload.webhookUrl)

        metricsRecorder.consumed(webhookUrlHash)

        when (val result = webhookClient.send(payload.webhookUrl, mapper.map(payload))) {
            is DeliveryResult.Success -> {
                metricsRecorder.webhookSucceeded(webhookUrlHash)
                log.info(
                    "notification delivery succeeded articleId={} webhookUrlHash={} eventSource={} responseStatusCode={}",
                    payload.articleId,
                    webhookUrlHash,
                    metadata.eventSource,
                    result.responseStatusCode,
                )
            }

            is DeliveryResult.Failure -> {
                metricsRecorder.webhookFailed(webhookUrlHash, result.failureType)
                val failedAt = clockProvider.now()
                val failedNotification = FailedNotification(
                    originalPayload = payload,
                    failureCause = FailureCause(
                        deliveryKey = deliveryKey,
                        articleId = payload.articleId,
                        webhookUrlHash = webhookUrlHash,
                        responseStatusCode = result.responseStatusCode,
                        errorMessage = result.errorMessage,
                        failedAt = failedAt,
                        eventSource = metadata.eventSource,
                    ),
                    recordedAt = failedAt,
                )

                try {
                    failurePublisher.publish(failedNotification)
                    metricsRecorder.failureRecorded(webhookUrlHash, result.failureType)
                    log.warn(
                        "notification delivery failed articleId={} webhookUrlHash={} eventSource={} responseStatusCode={} errorMessage={} failedAt={}",
                        payload.articleId,
                        webhookUrlHash,
                        metadata.eventSource,
                        result.responseStatusCode,
                        result.errorMessage,
                        failedAt,
                    )
                } catch (exception: RuntimeException) {
                    log.error(
                        "failed notification record failed articleId={} webhookUrlHash={} eventSource={} responseStatusCode={} errorMessage={} failedAt={}",
                        payload.articleId,
                        webhookUrlHash,
                        metadata.eventSource,
                        result.responseStatusCode,
                        exception.message,
                        failedAt,
                        exception,
                    )
                    throw exception
                }
            }
        }
    }
}
