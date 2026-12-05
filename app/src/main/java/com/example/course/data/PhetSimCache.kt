package com.example.course.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * The PhET "Area Builder" HTML5 sim, downloaded on first use and kept for offline use (never bundled in the APK).
 *
 * Version is pinned to 1.1.35 (built June 2025), whose file header says "This file is licensed under Creative
 * Commons Attribution 4.0". PhET relicensed later builds (1.1.37 and up, March 2026) under CC BY-NC 4.0, so the
 * app downloads exactly this build and checks its SHA-256 before using it. Only the minified, all-in-one
 * `_en.html` published by PhET is used, never PhET's GPL source code.
 */
class PhetSimCache(
    private val dir: File,
    private val open: (String) -> InputStream = ::httpGet
) {
    data class Sim(val id: String, val title: String, val version: String, val url: String, val sha256: String, val bytes: Long) {
        val fileName: String get() = "$id-$version-en.html"
        val attribution: String
            get() = "$title (version $version) by PhET Interactive Simulations, University of Colorado Boulder, licensed under " +
                "CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/). https://phet.colorado.edu"
    }

    fun file(sim: Sim): File = File(dir, sim.fileName)

    /** The cached sim if it is present and intact. */
    fun cached(sim: Sim): File? = file(sim).takeIf { it.isFile && it.length() == sim.bytes && sha256(it) == sim.sha256 }

    /** Downloads the sim once (size-capped, hash-checked, written atomically). */
    suspend fun download(sim: Sim, onProgress: (Float) -> Unit = {}): Result<File> = withContext(Dispatchers.IO) {
        cached(sim)?.let { return@withContext Result.success(it) }
        runCatching {
            dir.mkdirs()
            val tmp = File(dir, "${sim.fileName}.part")
            val digest = MessageDigest.getInstance("SHA-256")
            var total = 0L
            open(sim.url).use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > MAX_BYTES) throw IOException("Download is larger than expected")
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                        onProgress((total.toFloat() / sim.bytes).coerceAtMost(1f))
                    }
                }
            }
            val hash = digest.digest().joinToString("") { "%02x".format(it) }
            if (total != sim.bytes || hash != sim.sha256) {
                // Some Cloudflare edges inject their Web Analytics beacon into HTML responses. Remove exactly that
                // element and check the pinned hash again; anything else is rejected.
                val repaired = stripCloudflareBeacon(tmp.readBytes())
                if (repaired == null || repaired.size.toLong() != sim.bytes || sha256(repaired) != sim.sha256) {
                    tmp.delete()
                    throw IOException("The downloaded file did not match the pinned PhET build (got $total bytes, sha256 $hash)")
                }
                tmp.writeBytes(repaired)
            }
            val dest = file(sim)
            if (!tmp.renameTo(dest)) throw IOException("Could not save the sim")
            dest
        }
    }

    companion object {
        const val MAX_BYTES = 3L * 1024 * 1024

        val AREA_BUILDER = Sim(
            id = "area-builder", title = "Area Builder", version = "1.1.35",
            url = "https://phet.colorado.edu/sims/html/area-builder/1.1.35/area-builder_en.html",
            sha256 = "bb82da2f4dc03bef59f7dedffa4249aa8f602f2796eb9d19cbaa3d6c87b533a8",
            bytes = 1_258_124L
        )

        fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        private val CF_BEACON = Regex(
            "<script type=\"module\" src=\"https://static\\.cloudflareinsights\\.com/beacon\\.min\\.js/[^\"<>]*\"[^<>]*></script>\n(?=</body>)"
        )

        /**
         * The file with one Cloudflare Web Analytics beacon element (inserted just before `</body>`) removed, or null
         * if there is no such element. Only that exact shape is removed; the pinned hash is checked afterwards.
         */
        fun stripCloudflareBeacon(bytes: ByteArray): ByteArray? {
            val text = String(bytes, Charsets.ISO_8859_1) // byte-preserving
            val matches = CF_BEACON.findAll(text).toList()
            if (matches.size != 1) return null
            return text.removeRange(matches[0].range).toByteArray(Charsets.ISO_8859_1)
        }

        fun sha256(f: File): String {
            val d = MessageDigest.getInstance("SHA-256")
            f.inputStream().use { input ->
                val buf = ByteArray(32 * 1024)
                while (true) { val n = input.read(buf); if (n < 0) break; d.update(buf, 0, n) }
            }
            return d.digest().joinToString("") { "%02x".format(it) }
        }

        private fun httpGet(url: String): InputStream {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.instanceFollowRedirects = true
            c.setRequestProperty("User-Agent", "MathMastery/8.1 (Android; personal use)")
            // HttpURLConnection's default Accept lists text/html, and for HTML requests Cloudflare's edge adds its
            // analytics beacon to the page, which changes the bytes. Asking for any type returns PhET's file as built.
            c.setRequestProperty("Accept", "*/*")
            if (c.responseCode !in 200..299) throw IOException("HTTP ${c.responseCode}")
            return c.inputStream
        }
    }
}
