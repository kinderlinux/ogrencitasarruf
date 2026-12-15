package com.ogrencitasarruf.app.data.remote

import ogrencitasarruf.kinderlinux.com.github.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class GitHubAssetDto(
    @SerialName("name") val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = ""
)

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("body") val body: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("assets") val assets: List<GitHubAssetDto> = emptyList()
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersion: String) : UpdateCheckState
    data class UpdateAvailable(
        val latestVersion: String,
        val releaseName: String,
        val releaseNotes: String,
        val releaseUrl: String,
        val apkDownloadUrl: String
    ) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

object UpdateChecker {
    const val REPO_URL = "https://github.com/kinderlinux/ogrencitasarruf"
    private const val API_URL = "https://api.github.com/repos/kinderlinux/ogrencitasarruf/releases/latest"

    suspend fun checkForUpdates(): UpdateCheckState = withContext(Dispatchers.IO) {
        try {
            val url = URL(API_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "OgrenciTasarrufApp")
                setRequestProperty("Accept", "application/vnd.github+json")
            }

            val statusCode = connection.responseCode
            if (statusCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                val json = Json { ignoreUnknownKeys = true }
                val dto = json.decodeFromString<GitHubReleaseDto>(jsonString)

                val latestVersion = dto.tagName.removePrefix("v").trim()
                val currentVersion = BuildConfig.VERSION_NAME

                val apkAsset = dto.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                val apkUrl = apkAsset?.browserDownloadUrl?.takeIf { it.startsWith("https://github.com/kinderlinux/ogrencitasarruf/") }
                    ?: "$REPO_URL/releases/download/v$latestVersion/OgrenciTasarruf-v$latestVersion-debug.apk"

                if (isNewerVersion(latestVersion, currentVersion)) {
                    UpdateCheckState.UpdateAvailable(
                        latestVersion = latestVersion,
                        releaseName = dto.name.ifBlank { "v$latestVersion" },
                        releaseNotes = dto.body?.trim()?.takeIf { it.isNotEmpty() } ?: "Yeni sürüm yayınlandı.",
                        releaseUrl = dto.htmlUrl.ifBlank { "$REPO_URL/releases/latest" },
                        apkDownloadUrl = apkUrl
                    )
                } else {
                    UpdateCheckState.UpToDate(currentVersion = currentVersion)
                }
            } else {
                UpdateCheckState.Error("GitHub erişiminde sorun oluştu ($statusCode).")
            }
        } catch (e: Exception) {
            UpdateCheckState.Error("Bağlantı yok veya GitHub'a erişilemedi.")
        }
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        fun parse(v: String): List<Int> = v.split(".").mapNotNull { part ->
            part.takeWhile { c -> c.isDigit() }.toIntOrNull()
        }
        val l = parse(latest)
        val c = parse(current)
        val maxLen = maxOf(l.size, c.size)
        for (i in 0 until maxLen) {
            val lNum = l.getOrElse(i) { 0 }
            val cNum = c.getOrElse(i) { 0 }
            if (lNum > cNum) return true
            if (lNum < cNum) return false
        }
        return false
    }
}
