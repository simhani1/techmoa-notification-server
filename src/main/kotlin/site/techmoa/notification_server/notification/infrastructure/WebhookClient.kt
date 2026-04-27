package site.techmoa.notification_server.notification.infrastructure

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import site.techmoa.notification_server.notification.domain.DeliveryResult
import site.techmoa.notification_server.notification.domain.FailureType
import java.net.http.HttpTimeoutException
import java.net.http.HttpConnectTimeoutException
import java.net.SocketTimeoutException

interface WebhookSender {
    fun send(webhookUrl: String, payload: DiscordWebhookPayload): DeliveryResult
}

@Component
class WebhookClient(
    private val restClient: RestClient,
) : WebhookSender {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(webhookUrl: String, payload: DiscordWebhookPayload): DeliveryResult =
        try {
            restClient.post()
                .uri(webhookUrl)
                .body(payload)
                .exchange { _, response ->
                    val statusCode = response.statusCode.value()
                    if (statusCode == 200) {
                        DeliveryResult.Success(statusCode)
                    } else {
                        DeliveryResult.Failure(
                            responseStatusCode = statusCode,
                            errorMessage = "Unexpected webhook response status: $statusCode",
                            failureType = FailureType.NON_200_RESPONSE,
                        )
                    }
                } ?: DeliveryResult.Failure(
                responseStatusCode = null,
                errorMessage = "Webhook response handling returned no result",
                failureType = FailureType.NETWORK_ERROR,
            )
        } catch (exception: ResourceAccessException) {
            failureFromException(exception)
        } catch (exception: RestClientException) {
            failureFromException(exception)
        } catch (exception: IllegalArgumentException) {
            failureFromException(exception)
        }

    private fun failureFromException(exception: Exception): DeliveryResult.Failure {
        val failureType = if (exception.causedByTimeout()) FailureType.TIMEOUT else FailureType.NETWORK_ERROR
        log.debug("Webhook request failed", exception)
        return DeliveryResult.Failure(
            responseStatusCode = null,
            errorMessage = exception.message ?: exception.javaClass.simpleName,
            failureType = failureType,
        )
    }

    private fun Throwable.causedByTimeout(): Boolean {
        var cursor: Throwable? = this
        while (cursor != null) {
            if (
                cursor is SocketTimeoutException ||
                cursor is HttpTimeoutException ||
                cursor is HttpConnectTimeoutException
            ) {
                return true
            }
            cursor = cursor.cause
        }
        return false
    }
}
