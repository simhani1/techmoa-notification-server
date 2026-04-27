package site.techmoa.notification_server.config

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.listener.ContainerProperties
import org.springframework.kafka.support.serializer.JsonDeserializer
import site.techmoa.notification_server.notification.domain.OutboxPayload

@Configuration
class KafkaConfig {
    @Bean
    fun outboxPayloadConsumerFactory(
        @Value("\${spring.kafka.bootstrap-servers}") bootstrapServers: String,
        notificationProperties: NotificationProperties,
    ): ConsumerFactory<String, OutboxPayload> {
        val properties = mapOf(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
            ConsumerConfig.GROUP_ID_CONFIG to notificationProperties.consumerGroup,
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to JsonDeserializer::class.java,
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to "earliest",
            ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false,
            JsonDeserializer.TRUSTED_PACKAGES to "site.techmoa.notification_server.notification.domain",
            JsonDeserializer.VALUE_DEFAULT_TYPE to OutboxPayload::class.java.name,
        )
        return DefaultKafkaConsumerFactory(properties)
    }

    @Bean
    fun kafkaListenerContainerFactory(
        outboxPayloadConsumerFactory: ConsumerFactory<String, OutboxPayload>,
    ): ConcurrentKafkaListenerContainerFactory<String, OutboxPayload> {
        val factory = ConcurrentKafkaListenerContainerFactory<String, OutboxPayload>()
        factory.setConsumerFactory(outboxPayloadConsumerFactory)
        factory.containerProperties.setAckMode(ContainerProperties.AckMode.MANUAL)
        return factory
    }
}
