package site.techmoa.notification_server.notification.domain

import java.net.URI

data class OutboxPayload(
    val articleId: Long,
    val title: String,
    val link: String,
    val pubDate: Long,
    val blogName: String,
    val webhookUrl: String,
) {
    init {
        require(articleId > 0) { "articleId must be positive" }
        require(title.isNotBlank()) { "title must not be blank" }
        require(link.isAbsoluteUri()) { "link must be an absolute URL" }
        require(pubDate >= 0) { "pubDate must be non-negative" }
        require(blogName.isNotBlank()) { "blogName must not be blank" }
        require(webhookUrl.isAbsoluteUri()) { "webhookUrl must be an absolute URL" }
    }
}

private fun String.isAbsoluteUri(): Boolean = runCatching {
    val uri = URI.create(this)
    uri.isAbsolute && !uri.host.isNullOrBlank()
}.getOrDefault(false)
