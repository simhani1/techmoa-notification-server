package site.techmoa.notification_server.notification.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class DeliveryIdentityTest {
    @Test
    fun `delivery key is stable for same article and webhook`() {
        val first = DeliveryIdentity.deliveryKey(1, "https://example.com/webhook")
        val second = DeliveryIdentity.deliveryKey(1, "https://example.com/webhook")

        assertEquals(first, second)
        assertEquals(64, first.length)
    }

    @Test
    fun `delivery key changes when article or webhook changes`() {
        val base = DeliveryIdentity.deliveryKey(1, "https://example.com/webhook")

        assertNotEquals(base, DeliveryIdentity.deliveryKey(2, "https://example.com/webhook"))
        assertNotEquals(base, DeliveryIdentity.deliveryKey(1, "https://example.com/other"))
    }

    @Test
    fun `webhook url hash is stable and shorter than raw hash`() {
        val hash = DeliveryIdentity.webhookUrlHash("https://discord.com/api/webhooks/1/token")

        assertEquals(hash, DeliveryIdentity.webhookUrlHash("https://discord.com/api/webhooks/1/token"))
        assertEquals(16, hash.length)
    }
}
