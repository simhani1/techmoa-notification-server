package site.techmoa.notification_server.notification.application

import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import site.techmoa.notification_server.notification.domain.ConsumedEventMetadata
import site.techmoa.notification_server.notification.domain.OutboxPayload

@Component
class OutboxPayloadConsumer(
    private val deliveryService: NotificationDeliveryUseCase,
) {
    @KafkaListener(
        topics = ["\${notification.event-topic}"],
        groupId = "\${notification.consumer-group}",
        containerFactory = "kafkaListenerContainerFactory",
    )
    fun consume(
        @Payload payload: OutboxPayload,
        @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
        @Header(KafkaHeaders.RECEIVED_PARTITION) partition: Int,
        @Header(KafkaHeaders.OFFSET) offset: Long,
        acknowledgment: Acknowledgment,
    ) {
        deliveryService.deliver(
            payload = payload,
            metadata = ConsumedEventMetadata(
                topic = topic,
                partition = partition,
                offset = offset,
            ),
        )
        acknowledgment.acknowledge()
    }
}
