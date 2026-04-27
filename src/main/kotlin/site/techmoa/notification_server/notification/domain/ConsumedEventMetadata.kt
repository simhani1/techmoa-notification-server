package site.techmoa.notification_server.notification.domain

data class ConsumedEventMetadata(
    val topic: String,
    val partition: Int,
    val offset: Long,
) {
    val eventSource: String = "$topic/$partition/$offset"
}
