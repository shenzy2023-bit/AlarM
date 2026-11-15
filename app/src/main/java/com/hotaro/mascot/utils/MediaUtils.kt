package com.hotaro.mascot.utils

import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object MediaUtils {

    fun isSafeLocalContentUri(uriString: String): Boolean {
        if (uriString.isBlank()) return false
        val scheme = runCatching { Uri.parse(uriString).scheme?.lowercase() }.getOrNull()
        return scheme == ContentResolver.SCHEME_CONTENT ||
            scheme == ContentResolver.SCHEME_ANDROID_RESOURCE
    }

    suspend fun loadSampledImageBitmap(
        context: Context,
        uriString: String,
        maxDimensionPx: Int = 1080
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        if (!isSafeLocalContentUri(uriString)) return@withContext null
        runCatching {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > maxDimensionPx) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
            }
        }.getOrNull()
    }
}
