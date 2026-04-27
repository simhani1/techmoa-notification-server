package site.techmoa.notification_server.support

import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Instant

@Component
class ClockProvider(
    private val clock: Clock = Clock.systemUTC(),
) {
    fun now(): Instant = Instant.now(clock)
}
