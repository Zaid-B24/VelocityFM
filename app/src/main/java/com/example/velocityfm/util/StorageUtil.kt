package com.example.velocityfm.util

import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.text.format.Formatter
import com.example.velocityfm.data.model.StorageInfo // Import your new model
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

object StorageUtil {

    suspend fun getOptimizedStorageStatus(context: Context): StorageInfo = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getModernStorageStats(context)
        } else {
            getLegacyStorageStats(context)
        }
    }

    private fun getLegacyStorageStats(context: Context): StorageInfo {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)

        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong

        val totalSize = totalBlocks * blockSize
        val availableSize = availableBlocks * blockSize
        val usedSize = totalSize - availableSize

        val percent = if (totalSize > 0) {
            ((usedSize.toDouble() / totalSize.toDouble()) * 100).roundToInt()
        } else 0

        return StorageInfo(
            usedGb = Formatter.formatFileSize(context, usedSize),
            totalGb = Formatter.formatFileSize(context, totalSize),
            percent = percent,
            usedFloat = usedSize,
            totalFloat = totalSize
        )
    }

    // @RequiresApi annotation tells Android "This only runs on Android 8+"
    @androidx.annotation.RequiresApi(Build.VERSION_CODES.O)
    private fun getModernStorageStats(context: Context): StorageInfo {
        val storageStatsManager = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
        val uuid = StorageManager.UUID_DEFAULT

        return try {
            val totalBytes = storageStatsManager.getTotalBytes(uuid)
            val freeBytes = storageStatsManager.getFreeBytes(uuid)
            val usedBytes = totalBytes - freeBytes

            val percent = if (totalBytes > 0) {
                ((usedBytes.toDouble() / totalBytes.toDouble()) * 100).roundToInt()
            } else 0

            StorageInfo(
                usedGb = Formatter.formatFileSize(context, usedBytes),
                totalGb = Formatter.formatFileSize(context, totalBytes),
                percent = percent,
                usedFloat = usedBytes,
                totalFloat = totalBytes
            )
        } catch (e: Exception) {
            getLegacyStorageStats(context)
        }
    }
}