package site.techmoa.notification_server.notification.domain

sealed interface DeliveryResult {
    data class Success(
        val responseStatusCode: Int,
    ) : DeliveryResult

    data class Failure(
        val responseStatusCode: Int?,
        val errorMessage: String,
        val failureType: FailureType,
    ) : DeliveryResult
}

enum class FailureType {
    NON_200_RESPONSE,
    NETWORK_ERROR,
    TIMEOUT,
}
