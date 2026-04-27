package site.techmoa.notification_server.notification.application

import site.techmoa.notification_server.notification.domain.OutboxPayload
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OutboxPayloadContractTest {
    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `schema required fields match producer OutboxPayload`() {
        val schema = objectMapper.readTree(File("specs/001-webhook-notification-server/contracts/notification-event.schema.json"))
        val required = schema["required"].values().map { it.asText() }.toSet()

        assertEquals(setOf("articleId", "title", "link", "pubDate", "blogName", "webhookUrl"), required)
    }

    @Test
    fun `producer json deserializes to Kotlin OutboxPayload`() {
        val payload = objectMapper.readValue<OutboxPayload>(
            """
            {
              "articleId": 10,
              "title": "Spring Boot 4",
              "link": "https://example.com/spring",
              "pubDate": 1700000000000,
              "blogName": "TechMoa",
              "webhookUrl": "https://discord.com/api/webhooks/1/token"
            }
            """.trimIndent(),
        )

        assertEquals(10L, payload.articleId)
        assertTrue(payload.link.startsWith("https://"))
    }
}
