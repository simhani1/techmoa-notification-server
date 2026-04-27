package site.techmoa.notification_server.notification.infrastructure

import site.techmoa.notification_server.notification.domain.FailedNotification
import site.techmoa.notification_server.notification.domain.FailureCause
import site.techmoa.notification_server.notification.domain.samplePayload
import tools.jackson.module.kotlin.jacksonObjectMapper
import java.io.File
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FailedNotificationContractTest {
    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `failed-notification schema requires eventSource`() {
        val schema = objectMapper.readTree(File("specs/001-webhook-notification-server/contracts/failed-notification.schema.json"))
        val required = schema["properties"]["failureCause"]["required"].values().map { it.asText() }.toSet()

        assertTrue("eventSource" in required)
    }

    @Test
    fun `failed notification serializes original payload and failure cause`() {
        val failedNotification = FailedNotification(
            originalPayload = samplePayload(),
            failureCause = FailureCause(
                deliveryKey = "delivery-key",
                articleId = 1,
                webhookUrlHash = "hash",
                responseStatusCode = null,
                errorMessage = "timeout",
                failedAt = Instant.parse("2026-04-28T00:00:00Z"),
                eventSource = "events/1/10",
            ),
            recordedAt = Instant.parse("2026-04-28T00:00:00Z"),
        )

        val json = objectMapper.readTree(objectMapper.writeValueAsString(failedNotification))

        assertEquals(1, json["originalPayload"]["articleId"].asLong())
        assertEquals("events/1/10", json["failureCause"]["eventSource"].asText())
    }
}
