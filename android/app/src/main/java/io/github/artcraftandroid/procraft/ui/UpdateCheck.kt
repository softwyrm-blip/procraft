package io.github.artcraftandroid.procraft.ui

import io.github.artcraftandroid.procraft.tr
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Where this mod's releases are published: the fork whose workflow builds the themed APKs. */
internal const val UPDATE_REPO = "softwyrm-blip/procraft"

/** What checking [UPDATE_REPO]'s latest release found. */
internal sealed interface UpdateResult {
    /** A release newer than the one running: its version, notes and arm64 APK address (empty if the release has none). */
    data class Newer(val version: String, val notes: String, val apkUrl: String) : UpdateResult

    /** The latest release is the one running. */
    data object Latest : UpdateResult

    /** The check couldn't finish; [reason] says why, for the dialog. */
    data class Failed(val reason: String) : UpdateResult
}

/**
 * `theme-<version>-<run>` → `<version>` (the workflow tags its releases so), or "" if [tag] isn't one.
 */
internal fun versionOfTag(tag: String): String {
    if (!tag.startsWith("theme-")) return ""
    val rest = tag.removePrefix("theme-")
    val cut = rest.lastIndexOf('-')
    if (cut <= 0) return ""
    val run = rest.substring(cut + 1)
    if (run.isEmpty() || !run.all { it.isDigit() }) return ""
    return rest.substring(0, cut)
}

/**
 * Asks GitHub for the latest release of [UPDATE_REPO] and compares it with [currentVersion]
 * (the running app's version name). Blocking: call it on an IO dispatcher.
 */
internal fun checkForUpdate(currentVersion: String): UpdateResult {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL("https://api.github.com/repos/$UPDATE_REPO/releases/latest").openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ProCraft-Theme")
        }
        val code = conn.responseCode
        if (code == 403) return UpdateResult.Failed(tr("GitHub has had too many requests from here. Try again in an hour."))
        if (code != 200) return UpdateResult.Failed(tr("The server answered {0}.", code.toString()))
        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val json = JSONObject(body)
        val version = versionOfTag(json.optString("tag_name"))
        if (version.isEmpty()) return UpdateResult.Failed(tr("What came back can't be read."))
        if (version == currentVersion) return UpdateResult.Latest
        var apkUrl = ""
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.optString("name").endsWith("-arm64.apk")) {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }
        }
        UpdateResult.Newer(version, json.optString("body").trim(), apkUrl)
    } catch (e: Exception) {
        UpdateResult.Failed(e.message ?: tr("Couldn't connect. Check your internet connection."))
    } finally {
        conn?.disconnect()
    }
}
