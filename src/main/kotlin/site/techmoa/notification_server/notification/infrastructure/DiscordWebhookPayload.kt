package site.techmoa.notification_server.notification.infrastructure

data class DiscordWebhookPayload(
    val content: String,
    val embeds: List<DiscordEmbed> = emptyList(),
)

data class DiscordEmbed(
    val title: String,
    val url: String,
    val footer: DiscordFooter,
    val timestamp: String,
)

data class DiscordFooter(
    val text: String,
)
