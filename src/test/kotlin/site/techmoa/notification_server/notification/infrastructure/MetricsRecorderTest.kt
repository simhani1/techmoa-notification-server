package site.techmoa.notification_server.notification.infrastructure

import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import site.techmoa.notification_server.notification.domain.FailureType
import kotlin.test.Test
import kotlin.test.assertEquals

class MetricsRecorderTest {
    private val registry = SimpleMeterRegistry()
    private val recorder = MetricsRecorder(registry)

    @Test
    fun `increments required notification counters`() {
        recorder.consumed("hash")
        recorder.webhookSucceeded("hash")
        recorder.webhookFailed("hash", FailureType.NON_200_RESPONSE)
        recorder.failureRecorded("hash", FailureType.NON_200_RESPONSE)

        assertEquals(1.0, registry.counter("notifications.consumed", "webhookUrlHash", "hash").count())
        assertEquals(
            1.0,
            registry.counter(
                "notifications.webhook.succeeded",
                "webhookUrlHash",
                "hash",
                "result",
                "success",
            ).count(),
        )
        assertEquals(
            1.0,
            registry.counter(
                "notifications.webhook.failed",
                "webhookUrlHash",
                "hash",
                "result",
                "failure",
                "failureType",
                FailureType.NON_200_RESPONSE.name,
            ).count(),
        )
        assertEquals(
            1.0,
            registry.counter(
                "notifications.failure.recorded",
                "webhookUrlHash",
                "hash",
                "result",
                "failure",
                "failureType",
                FailureType.NON_200_RESPONSE.name,
            ).count(),
        )
    }
}
