package com.efe.alarm.utils

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object MediaUtils {

    private const val DEFAULT_MAX_BYTES = 10L * 1024 * 1024

    fun isSafeLocalContentUri(uri: Uri): Boolean {
        val scheme = uri.scheme?.lowercase() ?: return false
        return scheme == ContentResolver.SCHEME_CONTENT ||
            scheme == ContentResolver.SCHEME_ANDROID_RESOURCE
    }

    fun isSafeLocalContentUri(uriString: String): Boolean {
        if (uriString.isBlank()) return false
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        return isSafeLocalContentUri(uri)
    }

    fun isSafeAppMediaUri(context: Context, uri: Uri): Boolean {
        if (isSafeLocalContentUri(uri)) return true
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme == ContentResolver.SCHEME_FILE) {
            val path = uri.path ?: return false
            return runCatching {
                val targetCanonical = File(path).canonicalPath
                val filesDirCanonical = context.filesDir.canonicalPath
                targetCanonical.startsWith(filesDirCanonical + File.separator)
            }.getOrDefault(false)
        }
        return false
    }

    fun isSafeAppMediaUri(context: Context, uriString: String): Boolean {
        if (uriString.isBlank()) return false
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        return isSafeAppMediaUri(context, uri)
    }

    fun copyUriToInternalStorage(
        context: Context,
        sourceUri: Uri,
        subDir: String,
        allowedMimePrefix: String,
        maxBytes: Long = DEFAULT_MAX_BYTES
    ): Uri? {
        if (maxBytes <= 0L || !isSafeLocalContentUri(sourceUri)) return null

        val resolver = context.contentResolver
        val mimeType = runCatching { resolver.getType(sourceUri) }.getOrNull()
        if (mimeType != null && !mimeType.startsWith(allowedMimePrefix, ignoreCase = true)) {
            return null
        }

        val safeSubDir = subDir.trim('/').replace("..", "")
        if (safeSubDir.isBlank()) return null

        val targetDir = File(context.filesDir, safeSubDir)
        if (!targetDir.exists() && !targetDir.mkdirs()) return null

        val ext = mimeType
            ?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it.lowercase()) }
            ?.takeIf { it.isNotBlank() }
        val fileName = if (ext != null) {
            "${UUID.randomUUID()}.$ext"
        } else {
            UUID.randomUUID().toString()
        }
        val destFile = File(targetDir, fileName)

        return try {
            val copiedBytes = resolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > maxBytes) {
                            return@use -1L
                        }
                        output.write(buffer, 0, read)
                    }
                    total
                }
            } ?: return null

            if (copiedBytes <= 0L) {
                destFile.delete()
                null
            } else {
                Uri.fromFile(destFile)
            }
        } catch (_: Exception) {
            destFile.delete()
            null
        }
    }

    fun decodeSampledBitmapFromUri(
        context: Context,
        uri: Uri,
        reqWidth: Int = 1080,
        reqHeight: Int = 1920
    ): Bitmap? {
        if (!isSafeAppMediaUri(context, uri)) return null
        if (reqWidth <= 0 || reqHeight <= 0) return null

        return runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            val sampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight &&
                (halfWidth / inSampleSize) >= reqWidth
            ) {
                inSampleSize *= 2
            }
            while ((height / inSampleSize) > reqHeight * 2 ||
                (width / inSampleSize) > reqWidth * 2
            ) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    suspend fun loadSampledImageBitmap(
        context: Context,
        uriString: String,
        maxDimensionPx: Int = 1080
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        if (uriString.isBlank()) return@withContext null
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext null
        decodeSampledBitmapFromUri(
            context = context,
            uri = uri,
            reqWidth = maxDimensionPx,
            reqHeight = maxDimensionPx
        )?.asImageBitmap()
    }
}
