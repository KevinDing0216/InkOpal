package eu.kanade.tachiyomi.data.backup.webdav

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import tachiyomi.domain.backup.model.WebDavConfig

/**
 * Parses and normalizes WebDAV URLs without any Android dependencies so it can be unit tested.
 */
object WebDavPaths {

    fun normalizeBaseUrl(raw: String): HttpUrl {
        val value = raw.trim()
        if (value.isBlank()) {
            throw WebDavException(WebDavException.Type.NOT_CONFIGURED)
        }

        val parsed = value.toHttpUrlOrNull()
            ?: throw WebDavException(WebDavException.Type.INVALID_URL)
        if (parsed.scheme != "http" && parsed.scheme != "https") {
            throw WebDavException(WebDavException.Type.INVALID_URL)
        }
        if (parsed.query != null || parsed.fragment != null) {
            throw WebDavException(WebDavException.Type.INVALID_URL)
        }

        return if (parsed.encodedPath.endsWith("/")) {
            parsed
        } else {
            parsed.newBuilder().addPathSegment("").build()
        }
    }

    fun normalizeRemotePath(raw: String): String {
        val value = raw.trim().replace('\\', '/')
        if (value.isEmpty()) return WebDavConfig.DEFAULT_REMOTE_PATH
        if (value.endsWith("/")) {
            throw WebDavException(WebDavException.Type.INVALID_PATH)
        }

        val segments = value.split('/').filter { it.isNotBlank() }
        if (segments.isEmpty() || segments.any { it == "." || it == ".." }) {
            throw WebDavException(WebDavException.Type.INVALID_PATH)
        }
        return segments.joinToString("/")
    }

    fun resolveTarget(baseUrl: HttpUrl, rawRemotePath: String): HttpUrl {
        val builder = baseUrl.newBuilder()
        normalizeRemotePath(rawRemotePath).split('/').forEach(builder::addPathSegment)
        return builder.build()
    }

    fun parentUrls(baseUrl: HttpUrl, rawRemotePath: String): List<HttpUrl> {
        val directories = normalizeRemotePath(rawRemotePath).split('/').dropLast(1)
        if (directories.isEmpty()) return emptyList()

        return buildList {
            val builder = baseUrl.newBuilder()
            directories.forEach { directory ->
                builder.addPathSegment(directory)
                add(builder.build())
            }
        }
    }
}
