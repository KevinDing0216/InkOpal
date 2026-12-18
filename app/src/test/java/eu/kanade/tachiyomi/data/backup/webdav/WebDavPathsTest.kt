package eu.kanade.tachiyomi.data.backup.webdav

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import tachiyomi.domain.backup.model.WebDavConfig

class WebDavPathsTest {

    @Test
    fun `base URL is normalized with a trailing slash`() {
        assertEquals(
            "https://dav.example.com/dav/",
            WebDavPaths.normalizeBaseUrl("  https://dav.example.com/dav  ").toString(),
        )
        assertEquals(
            "https://dav.example.com/",
            WebDavPaths.normalizeBaseUrl("https://dav.example.com").toString(),
        )
    }

    @Test
    fun `remote path is normalized`() {
        assertEquals(
            "Shihon/backup.tachibk",
            WebDavPaths.normalizeRemotePath("\\Shihon\\\\backup.tachibk"),
        )
        assertEquals(
            "Shihon/sub/backup.tachibk",
            WebDavPaths.normalizeRemotePath("/Shihon//sub/backup.tachibk"),
        )
    }

    @Test
    fun `blank remote path uses default`() {
        assertEquals(
            WebDavConfig.DEFAULT_REMOTE_PATH,
            WebDavPaths.normalizeRemotePath("  "),
        )
    }

    @Test
    fun `target URL appends encoded segments to base path`() {
        val baseUrl = WebDavPaths.normalizeBaseUrl("https://dav.example.com/dav")
        val target = WebDavPaths.resolveTarget(baseUrl, "Shihon/my backup.tachibk")
        assertEquals("https://dav.example.com/dav/Shihon/my%20backup.tachibk", target.toString())
    }

    @Test
    fun `parent URLs are created from top to bottom`() {
        val baseUrl = WebDavPaths.normalizeBaseUrl("https://dav.example.com/dav/")
        val parents = WebDavPaths.parentUrls(baseUrl, "Shihon/sub/backup.tachibk")
        assertEquals(
            listOf(
                "https://dav.example.com/dav/Shihon",
                "https://dav.example.com/dav/Shihon/sub",
            ),
            parents.map { it.toString() },
        )
    }

    @Test
    fun `a path without a directory has no parent URLs`() {
        val baseUrl = WebDavPaths.normalizeBaseUrl("https://dav.example.com/dav/")
        assertEquals(emptyList<String>(), WebDavPaths.parentUrls(baseUrl, "backup.tachibk").map { it.toString() })
    }

    @Test
    fun `invalid URLs are rejected`() {
        val exception = assertThrows(WebDavException::class.java) {
            WebDavPaths.normalizeBaseUrl("not a URL")
        }
        assertEquals(WebDavException.Type.INVALID_URL, exception.type)
    }

    @Test
    fun `path traversal and directory paths are rejected`() {
        val traversal = assertThrows(WebDavException::class.java) {
            WebDavPaths.normalizeRemotePath("Shihon/../backup.tachibk")
        }
        assertEquals(WebDavException.Type.INVALID_PATH, traversal.type)

        val directory = assertThrows(WebDavException::class.java) {
            WebDavPaths.normalizeRemotePath("Shihon/backup/")
        }
        assertEquals(WebDavException.Type.INVALID_PATH, directory.type)
    }
}
