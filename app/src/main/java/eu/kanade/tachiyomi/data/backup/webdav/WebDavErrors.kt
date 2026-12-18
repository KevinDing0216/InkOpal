package eu.kanade.tachiyomi.data.backup.webdav

import android.content.Context
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR

fun Throwable.toWebDavErrorMessage(context: Context): String {
    if (this is WebDavException) {
        return when (type) {
            WebDavException.Type.NOT_CONFIGURED ->
                context.stringResource(MR.strings.webdav_error_not_configured)

            WebDavException.Type.INVALID_URL ->
                context.stringResource(MR.strings.webdav_error_invalid_url)

            WebDavException.Type.INVALID_PATH ->
                context.stringResource(MR.strings.webdav_error_invalid_path)

            WebDavException.Type.UNAUTHORIZED ->
                context.stringResource(MR.strings.webdav_error_unauthorized)

            WebDavException.Type.NOT_FOUND ->
                context.stringResource(MR.strings.webdav_error_not_found)

            WebDavException.Type.CONFLICT ->
                context.stringResource(MR.strings.webdav_error_conflict)

            WebDavException.Type.HTTP_ERROR ->
                context.stringResource(MR.strings.webdav_error_http, statusCode ?: 0)

            WebDavException.Type.NETWORK ->
                context.stringResource(MR.strings.webdav_error_network)

            WebDavException.Type.UNKNOWN ->
                context.stringResource(MR.strings.webdav_error_unknown)
        }
    }
    return message ?: context.stringResource(MR.strings.webdav_error_unknown)
}
