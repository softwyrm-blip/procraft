package io.github.artcraftandroid.procraft.ui

import io.github.artcraftandroid.procraft.tr
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Where this mod's releases are published: the fork whose workflow builds the themed APKs. */
internal const val UPDATE_REPO = "softwyrm-blip/procraft"

/** GitHub download mirrors tried after the direct address, in order, for networks where GitHub is slow or blocked. */
internal val UPDATE_MIRRORS = listOf(
    "https://gh.llkk.cc/",
    "https://hk.gh-proxy.com/",
    "https://gh-proxy.com/",
    "https://ghfast.top/",
    "https://ghproxy.net/",
)

/** What checking [UPDATE_REPO]'s latest release found. */
internal sealed interface UpdateResult {
    /**
     * A release newer than the one running: its version, notes, arm64 APK address (empty if the
     * release has none) and the APK's SHA-256 as the release notes give it (empty if they don't).
     */
    data class Newer(val version: String, val notes: String, val apkUrl: String, val sha256: String = "") : UpdateResult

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
 * Whether [candidate] is a strictly newer version than [current]: `X.Y.Z-theme.N` (this mod) and
 * `X.Y.Z-beta` (upstream) are understood, a theme build of the same base counting as newer than the
 * beta. Anything unrecognised is not newer, so a stale manifest or a withdrawn release can never
 * offer a downgrade as an "update".
 */
internal fun isNewerVersion(candidate: String, current: String): Boolean {
    fun parts(version: String): List<Int>? {
        val match = Regex("""^(\d+)\.(\d+)\.(\d+)(?:-theme\.(\d+)|-beta)?$""").matchEntire(version.trim()) ?: return null
        val (major, minor, patch, theme) = match.destructured
        // A plain/beta build of a base version sorts before every theme build of it.
        return listOf(major.toInt(), minor.toInt(), patch.toInt(), theme.toIntOrNull() ?: 0)
    }
    val next = parts(candidate) ?: return false
    val now = parts(current) ?: return candidate != current
    return next.zip(now).firstOrNull { (a, b) -> a != b }?.let { (a, b) -> a > b } ?: false
}

/** CDN copies of update.json (written by the workflow at each release), tried when the GitHub API fails. */
internal val UPDATE_MANIFESTS = listOf(
    "https://cdn.jsdelivr.net/gh/softwyrm-blip/procraft@main/update.json",
    "https://fastly.jsdelivr.net/gh/softwyrm-blip/procraft@main/update.json",
)

/**
 * Asks GitHub for the latest release of [UPDATE_REPO] and compares it with [currentVersion]
 * (the running app's version name); if the API can't be reached (blocked, slow, rate-limited),
 * falls back to the jsDelivr copies of update.json. Blocking: call it on an IO dispatcher.
 */
internal fun checkForUpdate(currentVersion: String): UpdateResult {
    val api = checkGitHubApi(currentVersion)
    if (api !is UpdateResult.Failed) return api
    for (url in UPDATE_MANIFESTS) {
        val viaCdn = checkManifest(url, currentVersion)
        if (viaCdn !is UpdateResult.Failed) return viaCdn
    }
    return api
}

/** The latest release straight from the GitHub API. */
private fun checkGitHubApi(currentVersion: String): UpdateResult {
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
        if (!isNewerVersion(version, currentVersion)) return UpdateResult.Latest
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
        val notes = json.optString("body").trim()
        val sha = Regex("(?i)sha-?256[:：]?\\s*([0-9a-f]{64})").find(notes)?.groupValues?.getOrNull(1)?.lowercase() ?: ""
        UpdateResult.Newer(version, notes, apkUrl, sha)
    } catch (e: Exception) {
        UpdateResult.Failed(e.message ?: tr("Couldn't connect. Check your internet connection."))
    } finally {
        conn?.disconnect()
    }
}

/** The latest release as update.json on the CDN says it. */
private fun checkManifest(url: String, currentVersion: String): UpdateResult {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ProCraft-Theme")
        }
        val code = conn.responseCode
        if (code != 200) return UpdateResult.Failed(tr("The server answered {0}.", code.toString()))
        val json = JSONObject(conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
        val version = json.optString("version")
        if (version.isEmpty()) return UpdateResult.Failed(tr("What came back can't be read."))
        if (!isNewerVersion(version, currentVersion)) return UpdateResult.Latest
        UpdateResult.Newer(version, json.optString("notes").trim(), json.optString("apkUrl"), json.optString("sha256").lowercase())
    } catch (e: Exception) {
        UpdateResult.Failed(e.message ?: tr("Couldn't connect. Check your internet connection."))
    } finally {
        conn?.disconnect()
    }
}

/** Where a downloaded update waits for the installer, in the app's cache (shared by FileProvider "updates"). */
internal fun updateFile(context: android.content.Context): java.io.File =
    java.io.File(java.io.File(context.cacheDir, "updates").apply { mkdirs() }, "procraft-update.apk")

/**
 * Downloads the APK at [url] into [target], calling [onProgress] with 0..100 as it goes (from the
 * calling thread: call this off the main one). Follows GitHub's redirects to its asset store and
 * returns whether the whole file arrived.
 */
internal fun downloadApk(url: String, target: java.io.File, onProgress: (Int) -> Unit): Boolean {
    if (url.isEmpty()) return false
    return try {
        var current = URL(url)
        if (current.protocol != "https") return false
        var redirects = 0
        var done = false
        while (!done && redirects <= 5) {
            val c = (current.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "ProCraft-Theme")
            }
            val code = c.responseCode
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                val location = c.getHeaderField("Location")
                c.disconnect()
                if (location.isNullOrEmpty()) return false
                current = URL(current, location)
                if (current.protocol != "https") return false
                redirects++
                continue
            }
            if (code != 200) {
                c.disconnect()
                return false
            }
            val total = c.contentLengthLong
            c.inputStream.use { input ->
                target.parentFile?.mkdirs()
                java.io.FileOutputStream(target).use { out ->
                    val buffer = ByteArray(64 * 1024)
                    var got = 0L
                    var last = -1
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        got += n
                        if (total > 0) {
                            val percent = ((got * 100) / total).toInt().coerceIn(0, 100)
                            if (percent != last) {
                                last = percent
                                onProgress(percent)
                            }
                        }
                    }
                }
            }
            c.disconnect()
            done = total <= 0 || target.length() == total
        }
        done
    } catch (e: Exception) {
        false
    }
}

/** [file]'s SHA-256 as lowercase hex, or "" if it can't be read. */
internal fun sha256Of(file: java.io.File): String = try {
    val digest = java.security.MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            digest.update(buffer, 0, n)
        }
    }
    digest.digest().joinToString("") { "%02x".format(it) }
} catch (e: Exception) {
    ""
}

/**
 * Downloads an update into [target], trying each address in [urls] in turn (the direct GitHub
 * address, then [UPDATE_MIRRORS]) until one delivers a file whose SHA-256 is [expectedSha256]
 * (when the release gave one). [onProgress] is called with 0..100 as each attempt goes.
 * Blocking: call it on an IO dispatcher.
 */
internal fun downloadUpdate(
    urls: List<String>,
    target: java.io.File,
    expectedSha256: String,
    onProgress: (Int) -> Unit,
): Boolean {
    // Third-party mirrors are only trusted with a SHA-256 to check against; without one,
    // only the direct GitHub address (the first) is tried.
    val candidates = if (expectedSha256.isEmpty()) urls.take(1) else urls
    for (url in candidates) {
        if (url.isEmpty()) continue
        target.delete()
        onProgress(0)
        val arrived = downloadApk(url, target, onProgress)
        if (!arrived) continue
        if (expectedSha256.isNotEmpty() && sha256Of(target) != expectedSha256) {
            target.delete()
            continue
        }
        return true
    }
    return false
}

/** Whether [file] is one of our APKs at [expectedVersion] (its package and version name match). */
@Suppress("DEPRECATION")
internal fun apkMatches(context: android.content.Context, file: java.io.File, expectedVersion: String): Boolean {
    val info = context.packageManager.getPackageArchiveInfo(file.absolutePath, 0) ?: return false
    return info.packageName == context.packageName && info.versionName == expectedVersion
}

/** Whether the app may open the system's installer for an APK (always before Android 8). */
internal fun canInstallApk(context: android.content.Context): Boolean =
    android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

/** Opens the system screen where this app is allowed to install APKs. */
internal fun openInstallSettings(context: android.content.Context) {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        runCatching {
            context.startActivity(
                android.content.Intent(
                    android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    android.net.Uri.parse("package:${context.packageName}"),
                ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

/** Hands [file] to the system's installer; returns whether the installer was opened. */
internal fun installApk(context: android.content.Context, file: java.io.File): Boolean = runCatching {
    val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".files", file)
    context.startActivity(
        android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        },
    )
}.isSuccess
