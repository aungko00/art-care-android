package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val publishedAt: String,
    val apkName: String,
    val apkSizeBytes: Long,
    val apkDownloadUrl: String,
    val apkApiAssetUrl: String
) {
    val cleanVersion: String
        get() = tagName.removePrefix("v").removePrefix("V").trim()

    val formattedSizeMb: String
        get() = if (apkSizeBytes > 0) {
            String.format(java.util.Locale.US, "%.2f MB", apkSizeBytes / (1024.0 * 1024.0))
        } else {
            "—"
        }
}

sealed interface UpdateCheckResult {
    data class UpdateAvailable(
        val release: ReleaseInfo,
        val history: List<ReleaseInfo>
    ) : UpdateCheckResult

    data class UpToDate(
        val history: List<ReleaseInfo>
    ) : UpdateCheckResult

    data class Error(
        val isAuthError: Boolean,
        val isNotFoundOrEmpty: Boolean,
        val detail: String
    ) : UpdateCheckResult
}

data class DownloadProgress(
    val percent: Int,
    val downloadedBytes: Long,
    val totalBytes: Long
)

object AppUpdateManager {

    private const val GITHUB_API_BASE = "https://api.github.com"
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000

    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME

    val currentVersionCode: Int
        get() = BuildConfig.VERSION_CODE

    val repoSlug: String
        get() = BuildConfig.GITHUB_REPO

    fun isNewerVersion(remoteTag: String, localVersion: String): Boolean {
        val remoteParts = parseVersionParts(remoteTag)
        val localParts = parseVersionParts(localVersion)
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        return cleaned.split('.', '-', '_')
            .mapNotNull { segment ->
                segment.takeWhile { it.isDigit() }.toIntOrNull()
            }
            .ifEmpty { listOf(0) }
    }

    suspend fun checkForUpdates(
        githubToken: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val endpoint = "$GITHUB_API_BASE/repos/$repoSlug/releases?per_page=10"
        var conn: HttpURLConnection? = null
        try {
            val url = URL(endpoint)
            if (url.protocol != "https") {
                return@withContext UpdateCheckResult.Error(false, false, "HTTPS required")
            }
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "ARTCare-Android/$currentVersionName")
                val cleanToken = githubToken.trim()
                if (cleanToken.isNotEmpty()) {
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                }
            }

            val code = conn.responseCode
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val releases = parseReleasesJson(body)
                    if (releases.isEmpty()) {
                        return@withContext UpdateCheckResult.Error(
                            isAuthError = false,
                            isNotFoundOrEmpty = true,
                            detail = "No releases published yet"
                        )
                    }
                    val latest = releases.first()
                    if (latest.apkDownloadUrl.isNotEmpty() && isNewerVersion(latest.tagName, currentVersionName)) {
                        UpdateCheckResult.UpdateAvailable(latest, releases)
                    } else {
                        UpdateCheckResult.UpToDate(releases)
                    }
                }
                HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN -> {
                    UpdateCheckResult.Error(
                        isAuthError = true,
                        isNotFoundOrEmpty = false,
                        detail = "HTTP $code"
                    )
                }
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    UpdateCheckResult.Error(
                        isAuthError = githubToken.isBlank(),
                        isNotFoundOrEmpty = true,
                        detail = "HTTP 404"
                    )
                }
                else -> {
                    UpdateCheckResult.Error(
                        isAuthError = false,
                        isNotFoundOrEmpty = false,
                        detail = "HTTP $code"
                    )
                }
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                isAuthError = false,
                isNotFoundOrEmpty = false,
                detail = e.localizedMessage ?: "Network error"
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: ReleaseInfo,
        githubToken: String,
        onProgress: (DownloadProgress) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            // Keep cache tidy by removing older APKs
            updatesDir.listFiles()?.forEach { file ->
                if (file.name.endsWith(".apk")) file.delete()
            }

            val safeName = release.apkName
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
                .let { if (it.endsWith(".apk", ignoreCase = true)) it else "ART-Care-${release.cleanVersion}.apk" }
            val targetFile = File(updatesDir, safeName)

            val useApiAsset = githubToken.isNotBlank() && release.apkApiAssetUrl.startsWith("https://")
            val initialUrl = if (useApiAsset) release.apkApiAssetUrl else release.apkDownloadUrl
            if (!initialUrl.startsWith("https://")) {
                return@withContext Result.failure(IllegalArgumentException("Invalid APK URL"))
            }

            var currentUrl = initialUrl
            var redirectCount = 0
            var connection: HttpURLConnection? = null
            var sendAuth = useApiAsset

            while (redirectCount < 6) {
                val url = URL(currentUrl)
                if (url.protocol != "https") {
                    return@withContext Result.failure(IllegalArgumentException("HTTPS required"))
                }
                val isGitHubHost = url.host.equals("api.github.com", ignoreCase = true) ||
                    url.host.equals("github.com", ignoreCase = true)

                connection = (url.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = 30_000
                    setRequestProperty("User-Agent", "ARTCare-Android/$currentVersionName")
                    if (sendAuth && isGitHubHost && githubToken.isNotBlank()) {
                        setRequestProperty("Accept", "application/octet-stream")
                        setRequestProperty("Authorization", "Bearer ${githubToken.trim()}")
                    }
                }

                val responseCode = connection.responseCode
                if (responseCode in 300..399) {
                    val location = connection.getHeaderField("Location")
                        ?: return@withContext Result.failure(IllegalStateException("Missing redirect URL"))
                    connection.disconnect()
                    currentUrl = location
                    // Do not forward GitHub token across redirects to CDN/storage hosts
                    sendAuth = false
                    redirectCount++
                    continue
                }

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    connection.disconnect()
                    return@withContext Result.failure(IllegalStateException("HTTP $responseCode"))
                }

                break
            }

            val finalConn = connection ?: return@withContext Result.failure(IllegalStateException("Connection failed"))
            try {
                val totalBytes = finalConn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
                var downloadedBytes = 0L
                var lastReportedPercent = -1

                BufferedInputStream(finalConn.inputStream).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val percent = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                0
                            }
                            if (percent != lastReportedPercent) {
                                lastReportedPercent = percent
                                onProgress(DownloadProgress(percent, downloadedBytes, totalBytes))
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(DownloadProgress(100, downloadedBytes, maxOf(totalBytes, downloadedBytes)))
                Result.success(targetFile)
            } finally {
                finalConn.disconnect()
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun installApk(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            try {
                val permissionIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permissionIntent)
            } catch (_: Exception) {
                // Ignored if blocked
            }
            return false
        }

        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun serializeReleases(releases: List<ReleaseInfo>): String {
        val array = JSONArray()
        releases.take(12).forEach { rel ->
            array.put(
                JSONObject().apply {
                    put("tag_name", rel.tagName)
                    put("name", rel.title)
                    put("body", rel.notes)
                    put("published_at", rel.publishedAt)
                    put("apk_name", rel.apkName)
                    put("apk_size", rel.apkSizeBytes)
                    put("apk_download_url", rel.apkDownloadUrl)
                    put("apk_api_url", rel.apkApiAssetUrl)
                }
            )
        }
        return array.toString()
    }

    fun deserializeCachedReleases(json: String): List<ReleaseInfo> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        ReleaseInfo(
                            tagName = obj.optString("tag_name"),
                            title = obj.optString("name"),
                            notes = obj.optString("body"),
                            publishedAt = obj.optString("published_at"),
                            apkName = obj.optString("apk_name"),
                            apkSizeBytes = obj.optLong("apk_size", 0L),
                            apkDownloadUrl = obj.optString("apk_download_url"),
                            apkApiAssetUrl = obj.optString("apk_api_url")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseReleasesJson(raw: String): List<ReleaseInfo> {
        val array = JSONArray(raw)
        val result = mutableListOf<ReleaseInfo>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optBoolean("draft", false)) continue
            val tag = obj.optString("tag_name").trim()
            if (tag.isEmpty()) continue
            val assets = obj.optJSONArray("assets")
            var apkName = ""
            var apkSize = 0L
            var apkDownloadUrl = ""
            var apkApiUrl = ""
            if (assets != null) {
                for (j in 0 until assets.length()) {
                    val asset = assets.optJSONObject(j) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkName = name
                        apkSize = asset.optLong("size", 0L)
                        apkDownloadUrl = asset.optString("browser_download_url")
                        apkApiUrl = asset.optString("url")
                        break
                    }
                }
            }
            val rawNotes = obj.optString("body").trim()
            result.add(
                ReleaseInfo(
                    tagName = tag,
                    title = obj.optString("name").ifBlank { tag },
                    notes = rawNotes,
                    publishedAt = obj.optString("published_at").take(10),
                    apkName = apkName,
                    apkSizeBytes = apkSize,
                    apkDownloadUrl = apkDownloadUrl,
                    apkApiAssetUrl = apkApiUrl
                )
            )
        }
        return result
    }
}
