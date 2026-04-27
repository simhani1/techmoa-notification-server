package site.techmoa.notification_server.notification.infrastructure

import site.techmoa.notification_server.notification.domain.samplePayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DiscordWebhookPayloadMapperTest {
    private val mapper = DiscordWebhookPayloadMapper()

    @Test
    fun `maps outbox payload to deterministic Discord payload`() {
        val result = mapper.map(samplePayload())

        assertTrue(result.content.contains("Kotlin News"))
        assertTrue(result.content.contains("Tech Blog"))
        assertEquals("Kotlin News", result.embeds.single().title)
        assertEquals("https://example.com/article", result.embeds.single().url)
        assertEquals("Tech Blog", result.embeds.single().footer.text)
        assertEquals("2023-11-14T22:13:20Z", result.embeds.single().timestamp)
    }
}
