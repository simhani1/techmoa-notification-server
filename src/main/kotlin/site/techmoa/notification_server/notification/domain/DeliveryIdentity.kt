package site.techmoa.notification_server.notification.domain

import java.security.MessageDigest

object DeliveryIdentity {
    fun deliveryKey(articleId: Long, webhookUrl: String): String =
        sha256("$articleId:$webhookUrl")

    fun webhookUrlHash(webhookUrl: String): String =
        sha256(webhookUrl).take(16)

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
