package site.techmoa.notification_server.notification.infrastructure

import org.springframework.stereotype.Component
import site.techmoa.notification_server.notification.domain.OutboxPayload
import java.time.Instant

@Component
class DiscordWebhookPayloadMapper {
    fun map(payload: OutboxPayload): DiscordWebhookPayload {
        val publishedAt = Instant.ofEpochMilli(payload.pubDate).toString()
        return DiscordWebhookPayload(
            content = "[${payload.blogName}] ${payload.title}\n${payload.link}",
            embeds = listOf(
                DiscordEmbed(
                    title = payload.title,
                    url = payload.link,
                    footer = DiscordFooter(text = payload.blogName),
                    timestamp = publishedAt,
                ),
            ),
        )
    }
}
