package com.example.selectfilepathdemo.infra.persistence

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

class SelectedFileCacheApi(
    private val contentResolver: ContentResolver,
    private val cacheDir: File,
) {

    fun copyToCache(uri: Uri): CachedSelectedFile {
        val displayName = queryDisplayName(uri) ?: "selected_file"
        val targetFile = File(cacheDir, buildCacheFileName(displayName))

        val inputStream = contentResolver.openInputStream(uri)
            ?: error("cannot open input stream for $uri")

        inputStream.use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return CachedSelectedFile(
            displayName = displayName,
            cachedAbsolutePath = targetFile.absolutePath,
            originalUri = uri.toString(),
        )
    }

    private fun queryDisplayName(uri: Uri): String? {
        return contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (columnIndex < 0 || !cursor.moveToFirst()) {
                return@use null
            }
            cursor.getString(columnIndex)
        }
    }

    private fun buildCacheFileName(displayName: String): String {
        val sanitizedName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val prefix = System.currentTimeMillis().toString()
        return "${prefix}_$sanitizedName"
    }
}
