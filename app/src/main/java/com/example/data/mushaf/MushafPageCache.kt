package com.example.data.mushaf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.example.data.seed.MushafPageMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.Collections
import java.util.concurrent.TimeUnit

/**
 * Fetches, memory-caches, and persistently stores standard 604-page Madinah Mushaf PNGs
 * (separate native light & dark themes, 1080x2160 crisp calligraphy) for smooth offline reading.
 */
class MushafPageCache(context: Context) {

    private val baseDir = File(context.filesDir, "mushaf_pages").apply { mkdirs() }
    private val inFlight: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    // Keep up to 10 decoded pages (~8-12 MB) in memory for instant RTL swiping
    private val memoryCache = object : LruCache<String, Bitmap>(10) {}

    private fun themeFolder(isDark: Boolean): String = if (isDark) "dark" else "light"
    private fun cacheKey(page: Int, isDark: Boolean): String = "${themeFolder(isDark)}_$page"

    private fun fileFor(page: Int, isDark: Boolean): File {
        val dir = File(baseDir, themeFolder(isDark)).apply { mkdirs() }
        return File(dir, "p$page.png")
    }

    fun getMemoryBitmap(page: Int, isDark: Boolean): Bitmap? =
        memoryCache.get(cacheKey(page, isDark))?.takeUnless { it.isRecycled }

    fun isPageCached(page: Int, isDark: Boolean): Boolean {
        val f = fileFor(page, isDark)
        return f.exists() && f.length() > 4_000L
    }

    suspend fun loadPageBitmap(page: Int, isDark: Boolean): Result<Bitmap> = withContext(Dispatchers.IO) {
        val safePage = page.coerceIn(1, MushafPageMap.TOTAL_PAGES)
        val key = cacheKey(safePage, isDark)

        getMemoryBitmap(safePage, isDark)?.let {
            return@withContext Result.success(it)
        }

        val targetFile = fileFor(safePage, isDark)
        if (targetFile.exists() && targetFile.length() > 4_000L) {
            decodeBitmapSafe(targetFile)?.let { bmp ->
                memoryCache.put(key, bmp)
                return@withContext Result.success(bmp)
            }
            targetFile.delete()
        }

        val theme = themeFolder(isDark)
        val candidateUrls = listOf(
            "https://cdn.jsdelivr.net/gh/SakinaDevGroup/mushaf-madani-cdn@main/$theme/p$safePage.png",
            "https://raw.githubusercontent.com/SakinaDevGroup/mushaf-madani-cdn/main/$theme/p$safePage.png"
        )

        var lastError: Exception? = null
        for (url in candidateUrls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "SakeenaQuranApp/1.0")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("HTTP ${response.code} loading Mushaf page $safePage")
                    }
                    val bytes = response.body?.bytes()
                        ?: throw IOException("Empty response body for page $safePage")
                    if (bytes.size < 4_000) {
                        throw IOException("Invalid image size for page $safePage")
                    }

                    val tmpFile = File(targetFile.parentFile, "${targetFile.name}.${System.nanoTime()}.tmp")
                    tmpFile.writeBytes(bytes)
                    val decoded = decodeBitmapSafe(tmpFile)
                    if (decoded == null) {
                        tmpFile.delete()
                        throw IOException("Corrupt PNG for page $safePage")
                    }
                    if (!tmpFile.renameTo(targetFile)) {
                        tmpFile.copyTo(targetFile, overwrite = true)
                        tmpFile.delete()
                    }
                    memoryCache.put(key, decoded)
                    return@withContext Result.success(decoded)
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        Result.failure(lastError ?: IOException("Unable to load page $safePage"))
    }

    fun prefetchAdjacent(currentPage: Int, isDark: Boolean) {
        val neighbors = listOf(currentPage + 1, currentPage - 1, currentPage + 2)
            .filter { it in 1..MushafPageMap.TOTAL_PAGES }
        for (page in neighbors) {
            val key = cacheKey(page, isDark)
            if (getMemoryBitmap(page, isDark) != null || !inFlight.add(key)) continue
            prefetchScope.launch {
                try {
                    loadPageBitmap(page, isDark)
                } finally {
                    inFlight.remove(key)
                }
            }
        }
    }

    private fun decodeBitmapSafe(file: File): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: Throwable) {
            null
        }
    }
}
