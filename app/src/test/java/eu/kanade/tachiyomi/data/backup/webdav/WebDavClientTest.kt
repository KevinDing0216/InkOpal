package eu.kanade.tachiyomi.data.backup.webdav

import com.sun.net.httpserver.HttpServer
import okhttp3.Credentials
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import tachiyomi.domain.backup.model.WebDavConfig
import java.net.InetSocketAddress
import java.nio.file.Files

class WebDavClientTest {

    private lateinit var server: HttpServer
    private val requests = mutableListOf<Pair<String, String>>()
    private var uploaded = ByteArray(0)

    @BeforeEach
    fun setUp() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.path
            requests += exchange.requestMethod to path
            if (exchange.requestHeaders.getFirst("Authorization") != EXPECTED_AUTH) {
                exchange.sendResponseHeaders(401, -1)
                exchange.close()
                return@createContext
            }

            when (exchange.requestMethod) {
                "PROPFIND" -> exchange.sendResponseHeaders(207, -1)
                "MKCOL" -> exchange.sendResponseHeaders(201, -1)
                "PUT" -> {
                    uploaded = exchange.requestBody.readBytes()
                    exchange.sendResponseHeaders(201, -1)
                }
                "GET" -> {
                    exchange.sendResponseHeaders(200, uploaded.size.toLong())
                    exchange.responseBody.use { it.write(uploaded) }
                }
                else -> exchange.sendResponseHeaders(405, -1)
            }
            exchange.close()
        }
        server.start()
    }

    @AfterEach
    fun tearDown() {
        server.stop(0)
    }

    @Test
    fun `connection test upload and download use the expected WebDAV requests`() {
        val client = WebDavClient()
        val config = WebDavConfig(
            baseUrl = "http://127.0.0.1:${server.address.port}/dav",
            username = "user",
            password = "pass",
            remotePath = "Shihon/backup.tachibk",
        )
        val sourceFile = Files.createTempFile("shihon-webdav-source", ".tachibk").toFile()
        val destinationFile = Files.createTempFile("shihon-webdav-destination", ".tachibk").toFile()

        try {
            val payload = byteArrayOf(0x1f, 0x8b.toByte(), 0x08, 0x00, 0x2a)
            sourceFile.writeBytes(payload)

            client.testConnection(config)
            client.upload(config, sourceFile)
            client.download(config, destinationFile)

            assertArrayEquals(payload, uploaded)
            assertArrayEquals(payload, destinationFile.readBytes())
            assertEquals(
                listOf(
                    "PROPFIND" to "/dav/",
                    "MKCOL" to "/dav/Shihon",
                    "PUT" to "/dav/Shihon/backup.tachibk",
                    "GET" to "/dav/Shihon/backup.tachibk",
                ),
                requests,
            )
        } finally {
            sourceFile.delete()
            destinationFile.delete()
        }
    }

    @Test
    fun `authentication failures are reported as unauthorized`() {
        val client = WebDavClient()
        val config = WebDavConfig(
            baseUrl = "http://127.0.0.1:${server.address.port}/dav",
            username = "wrong",
            password = "credentials",
        )

        val exception = assertThrows(WebDavException::class.java) {
            client.testConnection(config)
        }
        assertEquals(WebDavException.Type.UNAUTHORIZED, exception.type)
        assertEquals(401, exception.statusCode)
    }

    companion object {
        private val EXPECTED_AUTH = Credentials.basic("user", "pass", Charsets.UTF_8)
    }
}
