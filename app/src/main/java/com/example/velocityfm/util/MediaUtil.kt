package com.example.velocityfm.util

import android.content.Context
import android.provider.MediaStore
import android.text.format.Formatter
import com.example.velocityfm.data.model.CategoryStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object MediaUtil {

    suspend fun getMediaStats(context: Context): CategoryStats = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver

        // 1. Calculate Images
        val (imgSize, imgCount) = queryCategory(
            resolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )

        // 2. Calculate Videos
        val (vidSize, vidCount) = queryCategory(
            resolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        )

        // 3. Calculate Audio
        val (audSize, audCount) = queryCategory(
            resolver,
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        )

        // 4. Calculate Docs (A bit trickier, looking for PDFs and Text)
        val docMimeTypes = arrayOf(
            "application/pdf",
            "text/plain",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" // .docx
        )
        // We construct a query: "mime_type=? OR mime_type=? ..."
        val selection = docMimeTypes.joinToString(" OR ") { "mime_type=?" }

        val (docSize, docCount) = queryCategory(
            resolver,
            MediaStore.Files.getContentUri("external"),
            selection,
            docMimeTypes
        )

        return@withContext CategoryStats(
            imageSize = Formatter.formatFileSize(context, imgSize),
            videoSize = Formatter.formatFileSize(context, vidSize),
            audioSize = Formatter.formatFileSize(context, audSize),
            docSize = Formatter.formatFileSize(context, docSize),
            imageCount = imgCount,
            videoCount = vidCount,
            audioCount = audCount,
            docCount = docCount
        )
    }

    // Helper function to run the actual SQL query
    private fun queryCategory(
        resolver: android.content.ContentResolver,
        uri: android.net.Uri,
        selection: String? = null,
        selectionArgs: Array<String>? = null
    ): Pair<Long, Int> {
        var totalSize = 0L
        var count = 0

        // We only want the SIZE column
        val projection = arrayOf(MediaStore.MediaColumns.SIZE)

        try {
            resolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                while (cursor.moveToNext()) {
                    totalSize += cursor.getLong(sizeColumn)
                    count++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return Pair(totalSize, count)
    }
}