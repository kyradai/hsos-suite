package com.hsos.store

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class StoreRelease(
    val name: String,
    val tagName: String,
    val htmlUrl: String,
    val publishedAt: String,
    val assets: Map<String, String>,
) {
    fun downloadUrlFor(appId: String): String? = assets[assetFileName(appId)]

    companion object {
        fun assetFileName(appId: String): String = "$appId-release.apk"
        fun fromJson(json: JSONObject): StoreRelease {
            val assetsJson = json.optJSONArray("assets")
            val assets = buildMap {
                if (assetsJson != null) for (index in 0 until assetsJson.length()) {
                    val asset = assetsJson.optJSONObject(index) ?: continue
                    val name = asset.optString("name")
                    val url = asset.optString("browser_download_url")
                    if (name.isNotBlank() && url.startsWith("https://github.com/")) put(name, url)
                }
            }
            return StoreRelease(
                name = json.optString("name", json.optString("tag_name", "Latest release")),
                tagName = json.optString("tag_name"),
                htmlUrl = json.optString("html_url"),
                publishedAt = json.optString("published_at"),
                assets = assets,
            )
        }
    }
}

object StoreReleaseRepository {
    private const val RELEASE_API = "https://api.github.com/repos/kyradai/hsos-suite/releases/latest"
    fun fetchLatestRelease(): StoreRelease {
        val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "HSOS-Store-Android")
        }
        try {
            val status = connection.responseCode
            if (status !in 200..299) {
                throw IllegalStateException(when (status) {
                    404 -> "The repository or release is not publicly accessible yet."
                    403, 429 -> "GitHub temporarily rate-limited the release check. Try again later."
                    else -> "GitHub release check failed (HTTP $status)."
                })
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return StoreRelease.fromJson(JSONObject(body))
        } finally {
            connection.disconnect()
        }
    }
}
