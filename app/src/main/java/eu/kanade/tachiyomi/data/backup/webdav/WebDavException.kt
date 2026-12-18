package eu.kanade.tachiyomi.data.backup.webdav

import java.io.IOException

class WebDavException(
    val type: Type,
    val statusCode: Int? = null,
    cause: Throwable? = null,
) : IOException(cause?.message ?: type.name, cause) {
    enum class Type {
        NOT_CONFIGURED,
        INVALID_URL,
        INVALID_PATH,
        UNAUTHORIZED,
        NOT_FOUND,
        CONFLICT,
        HTTP_ERROR,
        NETWORK,
        UNKNOWN,
    }
}
