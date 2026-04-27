package site.techmoa.notification_server.notification.domain

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertEquals

class OutboxPayloadTest {
    @Test
    fun `valid payload keeps producer fields`() {
        val payload = samplePayload()

        assertEquals(1L, payload.articleId)
        assertEquals("Kotlin News", payload.title)
        assertEquals("https://example.com/article", payload.link)
        assertEquals(1_700_000_000_000L, payload.pubDate)
        assertEquals("Tech Blog", payload.blogName)
        assertEquals("https://discord.com/api/webhooks/1/token", payload.webhookUrl)
    }

    @Test
    fun `blank title is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            samplePayload(title = " ")
        }
    }

    @Test
    fun `relative link is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            samplePayload(link = "/article")
        }
    }

    @Test
    fun `negative pubDate is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            samplePayload(pubDate = -1)
        }
    }
}

fun samplePayload(
    articleId: Long = 1,
    title: String = "Kotlin News",
    link: String = "https://example.com/article",
    pubDate: Long = 1_700_000_000_000L,
    blogName: String = "Tech Blog",
    webhookUrl: String = "https://discord.com/api/webhooks/1/token",
) = OutboxPayload(
    articleId = articleId,
    title = title,
    link = link,
    pubDate = pubDate,
    blogName = blogName,
    webhookUrl = webhookUrl,
)
