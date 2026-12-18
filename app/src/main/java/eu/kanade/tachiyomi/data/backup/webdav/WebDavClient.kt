package eu.kanade.tachiyomi.data.backup.webdav

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import tachiyomi.domain.backup.model.WebDavConfig
import java.io.File
import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Inject
@SingleIn(AppScope::class)
class WebDavClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30.seconds)
        .readTimeout(60.seconds)
        .writeTimeout(120.seconds)
        .callTimeout(10.minutes)
        .retryOnConnectionFailure(true)
        .build()

    fun testConnection(config: WebDavConfig) {
        val baseUrl = WebDavPaths.normalizeBaseUrl(config.baseUrl)
        WebDavPaths.normalizeRemotePath(config.remotePath)

        val request = Request.Builder()
            .url(baseUrl)
            .withAuth(config)
            .method("PROPFIND", PROPFIND_BODY.toRequestBody(XML_MEDIA_TYPE))
            .header("Depth", "0")
            .build()

        execute(request).use { response ->
            if (!response.isSuccessful) throw response.toWebDavException()
        }
    }

    fun upload(config: WebDavConfig, file: File) {
        val baseUrl = WebDavPaths.normalizeBaseUrl(config.baseUrl)
        val remotePath = WebDavPaths.normalizeRemotePath(config.remotePath)

        WebDavPaths.parentUrls(baseUrl, remotePath).forEach { directoryUrl ->
            val request = Request.Builder()
                .url(directoryUrl)
                .withAuth(config)
                .method("MKCOL", null)
                .build()
            execute(request).use { response ->
                // Some servers reject MKCOL on an existing collection with 405.
                if (!response.isSuccessful && response.code != 405) {
                    throw response.toWebDavException()
                }
            }
        }

        val request = Request.Builder()
            .url(WebDavPaths.resolveTarget(baseUrl, remotePath))
            .withAuth(config)
            .put(file.asRequestBody(BINARY_MEDIA_TYPE))
            .header("Overwrite", "T")
            .build()
        execute(request).use { response ->
            if (!response.isSuccessful) throw response.toWebDavException()
        }
    }

    fun download(config: WebDavConfig, destination: File): File {
        val baseUrl = WebDavPaths.normalizeBaseUrl(config.baseUrl)
        val request = Request.Builder()
            .url(WebDavPaths.resolveTarget(baseUrl, config.remotePath))
            .withAuth(config)
            .get()
            .build()

        destination.parentFile?.mkdirs()
        try {
            execute(request).use { response ->
                if (!response.isSuccessful) throw response.toWebDavException()
                response.body.byteStream().use { input ->
                    destination.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
        } catch (e: WebDavException) {
            destination.delete()
            throw e
        } catch (e: IOException) {
            destination.delete()
            throw WebDavException(WebDavException.Type.UNKNOWN, cause = e)
        }
        return destination
    }

    private fun execute(request: Request): Response {
        return try {
            client.newCall(request).execute()
        } catch (e: IOException) {
            throw WebDavException(WebDavException.Type.NETWORK, cause = e)
        }
    }

    private fun Response.toWebDavException(): WebDavException {
        val type = when (code) {
            401, 403 -> WebDavException.Type.UNAUTHORIZED
            404 -> WebDavException.Type.NOT_FOUND
            409, 412 -> WebDavException.Type.CONFLICT
            else -> WebDavException.Type.HTTP_ERROR
        }
        return WebDavException(type, statusCode = code)
    }

    private fun Request.Builder.withAuth(config: WebDavConfig): Request.Builder = apply {
        if (config.username.isNotEmpty() || config.password.isNotEmpty()) {
            header(
                "Authorization",
                Credentials.basic(config.username, config.password, Charsets.UTF_8),
            )
        }
    }

    companion object {
        private val XML_MEDIA_TYPE = "application/xml; charset=utf-8".toMediaType()
        private val BINARY_MEDIA_TYPE = "application/octet-stream".toMediaType()
        private const val PROPFIND_BODY =
            """<?xml version="1.0" encoding="utf-8"?>""" +
                """<d:propfind xmlns:d="DAV:"><d:prop><d:resourcetype/></d:prop></d:propfind>"""
    }
}
