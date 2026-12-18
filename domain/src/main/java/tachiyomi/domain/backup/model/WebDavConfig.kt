package tachiyomi.domain.backup.model

data class WebDavConfig(
    val baseUrl: String = "",
    val username: String = "",
    val password: String = "",
    val remotePath: String = DEFAULT_REMOTE_PATH,
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank()

    companion object {
        const val DEFAULT_REMOTE_PATH = "Shihon/backup.tachibk"
    }
}
