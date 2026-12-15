package com.ogrencitasarruf.app.data.remote

import ogrencitasarruf.kinderlinux.com.github.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class UpdateManifestDto(
    val versionName: String = "",
    val releaseUrl: String = "",
    val apkUrl: String = "",
    val notes: String = ""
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
    private const val MANIFEST_URL = "$REPO_URL/releases/latest/download/update-manifest.json"

    suspend fun checkForUpdates(): UpdateCheckState = withContext(Dispatchers.IO) {
        try {
            val connection = (URL(MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "OgrenciTasarrufApp")
                instanceFollowRedirects = true
            }

            val statusCode = connection.responseCode
            if (statusCode == 200) {
                val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                val manifest = Json { ignoreUnknownKeys = true }
                    .decodeFromString<UpdateManifestDto>(jsonString)

                val latestVersion = manifest.versionName.removePrefix("v").trim()
                val currentVersion = BuildConfig.VERSION_NAME

                if (latestVersion.isBlank()) {
                    return@withContext UpdateCheckState.Error("Güncelleme bilgisi okunamadı.")
                }

                if (isNewerVersion(latestVersion, currentVersion)) {
                    val safeApkUrl = manifest.apkUrl
                        .takeIf { it.startsWith("$REPO_URL/releases/download/") }
                        ?: "$REPO_URL/releases/download/v$latestVersion/OgrenciTasarruf-v$latestVersion-debug.apk"

                    UpdateCheckState.UpdateAvailable(
                        latestVersion = latestVersion,
                        releaseName = "v$latestVersion",
                        releaseNotes = manifest.notes.trim().ifBlank { "Yeni sürüm yayınlandı." },
                        releaseUrl = manifest.releaseUrl.ifBlank { "$REPO_URL/releases/latest" },
                        apkDownloadUrl = safeApkUrl
                    )
                } else {
                    UpdateCheckState.UpToDate(currentVersion = currentVersion)
                }
            } else {
                val message = if (statusCode == 403) {
                    "GitHub şu an yoğun (403). Lütfen biraz sonra tekrar deneyin."
                } else {
                    "GitHub erişiminde sorun oluştu ($statusCode)."
                }
                UpdateCheckState.Error(message)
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
