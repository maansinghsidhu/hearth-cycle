package com.northfield.hearthcycle.data.engine

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.northfield.hearthcycle.domain.engine.CsvCodec

fun ContentResolver.readBoundedBytes(
    uri: Uri,
    maxBytes: Int = CsvCodec.MAX_IMPORT_BYTES,
): ByteArray? =
    runCatching {
        openInputStream(uri)?.use { stream ->
            val raw = stream.readBytes()
            if (raw.size > maxBytes) null else raw
        }
    }.getOrNull()

fun ContentResolver.decodeBoundedBitmap(
    uri: Uri,
    maxEdgePx: Int = 1280,
): Bitmap? =
    runCatching {
        val raw = readBoundedBytes(uri, maxBytes = 8 * 1024 * 1024) ?: return null
        val bounds =
            BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxEdgePx || bounds.outHeight / sample > maxEdgePx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, opts)
    }.getOrNull()
