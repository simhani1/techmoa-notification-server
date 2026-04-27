package site.techmoa.notification_server.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.web.client.RestClient
import java.net.http.HttpClient
import java.time.Duration

@Configuration
class WebhookClientConfig {
    @Bean
    fun restClient(properties: NotificationProperties): RestClient {
        val timeout = Duration.ofMillis(properties.webhookRequestTimeoutMs)
        val httpClient = HttpClient.newBuilder()
            .connectTimeout(timeout)
            .build()
        val requestFactory = JdkClientHttpRequestFactory(httpClient)
        requestFactory.setReadTimeout(timeout)
        return RestClient.builder()
            .requestFactory(requestFactory)
            .build()
    }
}
