package com.buge.player.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections

object ArtworkPalette {
    private val frameCache = object : LruCache<String, Bitmap>(12) {}

    suspend fun firstVideoFrame(context: Context, uri: String): Bitmap? = withContext(Dispatchers.IO) {
        synchronized(frameCache) { frameCache.get(uri)?.let { return@withContext it } }
        val frame = runCatching {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, android.net.Uri.parse(uri))
                retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime(1_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } finally {
                retriever.release()
            }
        }.getOrNull()
        if (frame != null) synchronized(frameCache) { frameCache.put(uri, frame) }
        frame
    }
}
