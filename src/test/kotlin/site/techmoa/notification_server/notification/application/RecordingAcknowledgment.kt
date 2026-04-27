package site.techmoa.notification_server.notification.application

import org.springframework.kafka.support.Acknowledgment
import java.time.Duration

class RecordingAcknowledgment : Acknowledgment {
    var acknowledged = false

    override fun acknowledge() {
        acknowledged = true
    }

    override fun nack(sleep: Duration) {
        throw UnsupportedOperationException("nack is not used in these tests")
    }
}
