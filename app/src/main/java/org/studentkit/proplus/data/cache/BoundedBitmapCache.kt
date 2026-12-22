package org.studentkit.proplus.data.cache

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Hardware-tuned thumbnail cache strictly bounded in kilobytes (2,048 KB = 2 MB ceiling)
 * for 3GB RAM / Unisoc T603 / PowerVR GE8322 devices.
 */
object BoundedBitmapCache {
    private const val MAX_CACHE_KB = 2048

    private val cache = object : LruCache<String, Bitmap>(MAX_CACHE_KB) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return (bitmap.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    fun get(key: String): Bitmap? = cache.get(key)

    fun put(key: String, bitmap: Bitmap) {
        cache.put(key, bitmap)
    }

    fun currentSizeKb(): Int = cache.size()

    fun maxSizeKb(): Int = cache.maxSize()

    fun evictAll() {
        cache.evictAll()
    }

    fun onTrimMemory(level: Int) {
        if (level >= 40) {
            cache.evictAll()
        } else if (level >= 15) {
            cache.trimToSize(MAX_CACHE_KB / 2)
        }
    }

    suspend fun loadThumbnail(file: File, targetSizePx: Int = 160): Bitmap? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        val key = "${file.absolutePath}_${file.lastModified()}_$targetSizePx"
        cache.get(key)?.let { return@withContext it }

        val bmp = when (file.extension.lowercase()) {
            "png", "jpg", "jpeg", "webp" -> decodeSampledImage(file, targetSizePx)
            "pdf" -> renderPdfFirstPage(file, targetSizePx)
            else -> null
        }

        if (bmp != null) {
            cache.put(key, bmp)
        }
        bmp
    }

    private fun decodeSampledImage(file: File, reqSize: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var inSample = 1
            while ((bounds.outHeight / inSample) > reqSize * 2 || (bounds.outWidth / inSample) > reqSize * 2) {
                inSample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = inSample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: Throwable) {
            null
        }
    }

    private fun renderPdfFirstPage(file: File, reqWidth: Int): Bitmap? {
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount <= 0) return null
                    renderer.openPage(0).use { page ->
                        val ratio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                        val w = reqWidth.coerceIn(96, 200)
                        val h = (w * ratio).toInt().coerceIn(96, 280)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }
        } catch (_: Throwable) {
            null
        }
    }
}
