package site.techmoa.notification_server.notification.infrastructure

import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import site.techmoa.notification_server.config.NotificationProperties
import site.techmoa.notification_server.notification.domain.FailedNotification
import java.time.Duration
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException

interface FailureRecorder {
    fun publish(failedNotification: FailedNotification)
}

@Component
class FailurePublisher(
    private val kafkaTemplate: KafkaTemplate<String, FailedNotification>,
    private val properties: NotificationProperties,
) : FailureRecorder {
    override fun publish(failedNotification: FailedNotification) {
        try {
            kafkaTemplate
                .send(properties.failedTopic, failedNotification.failureCause.deliveryKey, failedNotification)
                .get(Duration.ofSeconds(10).toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)
        } catch (exception: InterruptedException) {
            Thread.currentThread().interrupt()
            throw IllegalStateException("Failed notification publish was interrupted", exception)
        } catch (exception: ExecutionException) {
            throw IllegalStateException("Failed notification publish failed", exception)
        } catch (exception: TimeoutException) {
            throw IllegalStateException("Failed notification publish timed out", exception)
        }
    }
}
