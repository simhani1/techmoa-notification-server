package site.techmoa.notification_server.notification.infrastructure

import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.web.client.RestClient
import site.techmoa.notification_server.notification.domain.DeliveryResult
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.http.HttpClient
import java.time.Duration
import com.sun.net.httpserver.HttpServer
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class WebhookClientTest {
    private val servers = mutableListOf<HttpServer>()

    @AfterTest
    fun tearDown() {
        servers.forEach { it.stop(0) }
        servers.clear()
    }

    @Test
    fun `HTTP 200 OK is success`() {
        val server = serverReturning(200)
        val result = client().send(server.url(), sampleDiscordPayload())

        val success = assertIs<DeliveryResult.Success>(result)
        assertEquals(200, success.responseStatusCode)
    }

    private fun serverReturning(status: Int): HttpServer {
        val server = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        server.createContext("/") { exchange ->
            exchange.sendResponseHeaders(status, 0)
            exchange.responseBody.use { it.write(ByteArray(0)) }
        }
        server.start()
        servers += server
        return server
    }

    private fun HttpServer.url(): String = "http://localhost:${address.port}/"
}

class WebhookFailureClassificationTest {
    private val servers = mutableListOf<HttpServer>()

    @AfterTest
    fun tearDown() {
        servers.forEach { it.stop(0) }
        servers.clear()
    }

    @Test
    fun `non-200 response is failure`() {
        val server = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        server.createContext("/") { exchange ->
            exchange.sendResponseHeaders(500, 0)
            exchange.responseBody.use { it.write(ByteArray(0)) }
        }
        server.start()
        servers += server

        val result = client().send("http://localhost:${server.address.port}/", sampleDiscordPayload())

        val failure = assertIs<DeliveryResult.Failure>(result)
        assertEquals(500, failure.responseStatusCode)
    }
}

class WebhookNetworkFailureTest {
    @Test
    fun `connection failure is network failure`() {
        val port = ServerSocket(0).use { it.localPort }

        val result = client().send("http://localhost:$port/", sampleDiscordPayload())

        val failure = assertIs<DeliveryResult.Failure>(result)
        assertEquals(null, failure.responseStatusCode)
    }
}

class WebhookTimeoutFailureTest {
    private val servers = mutableListOf<HttpServer>()

    @AfterTest
    fun tearDown() {
        servers.forEach { it.stop(0) }
        servers.clear()
    }

    @Test
    fun `slow response is timeout failure`() {
        val server = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        server.createContext("/") { exchange ->
            Thread.sleep(500)
            exchange.sendResponseHeaders(200, 0)
            exchange.responseBody.use { it.write(ByteArray(0)) }
        }
        server.start()
        servers += server

        val result = client(timeout = Duration.ofMillis(100))
            .send("http://localhost:${server.address.port}/", sampleDiscordPayload())

        val failure = assertIs<DeliveryResult.Failure>(result)
        assertEquals(null, failure.responseStatusCode)
    }
}

private fun client(timeout: Duration = Duration.ofSeconds(2)): WebhookClient {
    val httpClient = HttpClient.newBuilder().connectTimeout(timeout).build()
    val requestFactory = JdkClientHttpRequestFactory(httpClient)
    requestFactory.setReadTimeout(timeout)
    return WebhookClient(RestClient.builder().requestFactory(requestFactory).build())
}

private fun sampleDiscordPayload() = DiscordWebhookPayload(content = "hello")
