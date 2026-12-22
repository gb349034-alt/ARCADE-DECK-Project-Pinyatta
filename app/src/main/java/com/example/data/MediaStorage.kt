package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class SavedMedia(
    val path: String,
    val type: TileMediaType,
)

data class SavedMusic(
    val path: String,
    val label: String,
)

data class SavedFont(
    val path: String,
    val label: String,
)

class MediaStorage(private val context: Context) {
    private val mediaDir: File
        get() = File(context.filesDir, MEDIA_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val musicDir: File
        get() = File(context.filesDir, MUSIC_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val watermarkDir: File
        get() = File(context.filesDir, WATERMARK_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val iconDir: File
        get() = File(context.filesDir, ICON_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val fontDir: File
        get() = File(context.filesDir, FONT_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val backgroundDir: File
        get() = File(context.filesDir, BACKGROUND_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val appIconCacheDir: File
        get() = File(context.filesDir, APP_ICON_CACHE_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val focusAudioDir: File
        get() = File(context.filesDir, FOCUS_AUDIO_DIR_NAME).apply { if (!exists()) mkdirs() }

    suspend fun copyMediaFromUri(
        uri: Uri,
        hintType: TileMediaType,
    ): SavedMedia? = copyVisualMedia(uri, hintType, mediaDir, "tile")

    suspend fun copyWatermarkFromUri(
        uri: Uri,
        hintType: TileMediaType,
    ): SavedMedia? = copyVisualMedia(uri, hintType, watermarkDir, "wm")

    suspend fun copyBackgroundFromUri(
        uri: Uri,
        hintType: TileMediaType,
    ): SavedMedia? = copyVisualMedia(uri, hintType, backgroundDir, "bg")

    private suspend fun copyVisualMedia(
        uri: Uri,
        hintType: TileMediaType,
        targetDir: File,
        prefix: String,
    ): SavedMedia? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri)?.lowercase().orEmpty()
            val resolvedType = when {
                mimeType.contains("gif") -> TileMediaType.GIF
                mimeType.startsWith("video/") -> TileMediaType.VIDEO
                mimeType.startsWith("image/") -> TileMediaType.IMAGE
                hintType == TileMediaType.GIF -> TileMediaType.GIF
                hintType == TileMediaType.VIDEO -> TileMediaType.VIDEO
                else -> TileMediaType.IMAGE
            }

            val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            val ext = when {
                resolvedType == TileMediaType.GIF -> "gif"
                !extFromMime.isNullOrBlank() -> extFromMime
                resolvedType == TileMediaType.VIDEO -> "mp4"
                else -> "jpg"
            }

            val destination = File(targetDir, "${prefix}_${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: return@withContext null

            if (destination.length() <= 0L) {
                destination.delete()
                return@withContext null
            }

            SavedMedia(path = destination.absolutePath, type = resolvedType)
        }.getOrNull()
    }

    suspend fun copyMusicFromUri(uri: Uri): SavedMusic? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val displayName = queryDisplayName(uri) ?: "Background Track"
            val mimeType = resolver.getType(uri)?.lowercase().orEmpty()
            val extFromName = displayName.substringAfterLast('.', "").lowercase()
            val ext = when {
                extFromName == "mp3" || mimeType.contains("mpeg") -> "mp3"
                extFromName == "mp4" || mimeType.contains("mp4") -> "mp4"
                extFromName.isNotBlank() && extFromName.length <= 5 -> extFromName
                else -> MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "mp3"
            }

            val destination = File(musicDir, "track_${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: return@withContext null

            if (destination.length() <= 0L) {
                destination.delete()
                return@withContext null
            }

            SavedMusic(path = destination.absolutePath, label = displayName)
        }.getOrNull()
    }

    suspend fun copyFocusAudioFromUri(uri: Uri): SavedMusic? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val displayName = queryDisplayName(uri) ?: "Focus Audio"
            val mimeType = resolver.getType(uri)?.lowercase().orEmpty()
            val extFromName = displayName.substringAfterLast('.', "").lowercase()
            val ext = when {
                extFromName == "mp3" || mimeType.contains("mpeg") -> "mp3"
                extFromName == "mp4" || mimeType.contains("mp4") -> "mp4"
                extFromName.isNotBlank() && extFromName.length <= 5 -> extFromName
                else -> MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "mp3"
            }

            val destination = File(focusAudioDir, "focus_${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: return@withContext null

            if (destination.length() <= 0L) {
                destination.delete()
                return@withContext null
            }

            SavedMusic(path = destination.absolutePath, label = displayName)
        }.getOrNull()
    }

    fun queryDisplayNamePublic(uri: Uri): String? = queryDisplayName(uri)

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
                }
        }.getOrNull()
    }

    suspend fun saveBitmapAsIcon(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(iconDir, "icon_${UUID.randomUUID()}.png")
            file.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (file.length() > 0L) file.absolutePath else {
                file.delete()
                null
            }
        }.getOrNull()
    }

    suspend fun saveDrawableAsIcon(drawable: Drawable?, targetSizePx: Int = 192): String? = withContext(Dispatchers.IO) {
        if (drawable == null) return@withContext null
        runCatching {
            val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(targetSizePx * 2) ?: targetSizePx
            val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(targetSizePx * 2) ?: targetSizePx
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            val path = saveBitmapAsIcon(bitmap)
            bitmap.recycle()
            path
        }.getOrNull()
    }

    private fun cachedAppIconFile(packageName: String): File {
        val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(appIconCacheDir, "$safeName.png")
    }

    fun getUpToDateCachedAppIconPath(packageName: String, lastUpdateTime: Long): String? {
        val file = cachedAppIconFile(packageName)
        return if (file.exists() && file.length() > 0L && (lastUpdateTime <= 0L || file.lastModified() >= lastUpdateTime)) {
            file.absolutePath
        } else {
            null
        }
    }

    fun loadAllCachedAppIconPaths(): Map<String, String> {
        val files = appIconCacheDir.listFiles() ?: return emptyMap()
        return buildMap {
            files.forEach { file ->
                if (file.isFile && file.extension == "png" && file.length() > 0L) {
                    put(file.nameWithoutExtension, file.absolutePath)
                }
            }
        }
    }

    fun saveAppIconToCacheSync(
        packageName: String,
        drawable: Drawable?,
        lastUpdateTime: Long,
        targetSizePx: Int = 192,
    ): String? {
        val file = cachedAppIconFile(packageName)
        if (file.exists() && file.length() > 0L && (lastUpdateTime <= 0L || file.lastModified() >= lastUpdateTime)) {
            return file.absolutePath
        }
        if (drawable == null) return null
        return runCatching {
            val size = targetSizePx.coerceIn(96, 256)
            val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceIn(64, size) ?: size
            val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceIn(64, size) ?: size
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            val tmp = File(appIconCacheDir, "${file.name}.tmp")
            tmp.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            bitmap.recycle()
            if (tmp.length() > 0L) {
                tmp.renameTo(file)
                if (lastUpdateTime > 0L) {
                    runCatching { file.setLastModified(maxOf(System.currentTimeMillis(), lastUpdateTime)) }
                }
                file.absolutePath
            } else {
                tmp.delete()
                null
            }
        }.getOrNull()
    }

    suspend fun duplicateIconFile(sourcePath: String?): String? = withContext(Dispatchers.IO) {
        if (sourcePath.isNullOrBlank()) return@withContext null
        runCatching {
            val source = File(sourcePath)
            if (!source.exists()) return@withContext null
            val copy = File(iconDir, "icon_${UUID.randomUUID()}.png")
            source.copyTo(copy, overwrite = true)
            copy.absolutePath
        }.getOrNull()
    }

    suspend fun duplicateMediaFile(sourcePath: String?): String? = withContext(Dispatchers.IO) {
        if (sourcePath.isNullOrBlank()) return@withContext null
        runCatching {
            val source = File(sourcePath)
            if (!source.exists()) return@withContext null
            val ext = source.extension.ifBlank { "bin" }
            val copy = File(mediaDir, "tile_${UUID.randomUUID()}.$ext")
            source.copyTo(copy, overwrite = true)
            copy.absolutePath
        }.getOrNull()
    }

    suspend fun copyFontFromUri(uri: Uri): SavedFont? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val displayName = queryDisplayName(uri) ?: "Custom Font"
            val ext = displayName.substringAfterLast('.', "").lowercase()
            val resolvedExt = if (ext == "otf") "otf" else "ttf"
            val destination = File(fontDir, "font_${UUID.randomUUID()}.$resolvedExt")
            resolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: return@withContext null
            if (destination.length() <= 0L) {
                destination.delete()
                return@withContext null
            }
            // Validate font parses cleanly before saving
            val parsed = runCatching { Typeface.createFromFile(destination) }.getOrNull()
            if (parsed == null) {
                destination.delete()
                return@withContext null
            }
            val cleanLabel = displayName.substringBeforeLast('.').ifBlank { displayName }
            SavedFont(path = destination.absolutePath, label = cleanLabel)
        }.getOrNull()
    }

    suspend fun deleteMediaFile(path: String?) = deleteFileInDir(path, mediaDir)
    suspend fun deleteMusicFile(path: String?) = deleteFileInDir(path, musicDir)
    suspend fun deleteWatermarkFile(path: String?) = deleteFileInDir(path, watermarkDir)
    suspend fun deleteIconFile(path: String?) = deleteFileInDir(path, iconDir)
    suspend fun deleteFontFile(path: String?) = deleteFileInDir(path, fontDir)
    suspend fun deleteBackgroundFile(path: String?) = deleteFileInDir(path, backgroundDir)
    suspend fun deleteFocusAudioFile(path: String?) = deleteFileInDir(path, focusAudioDir)

    private suspend fun deleteFileInDir(path: String?, dir: File) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile?.absolutePath == dir.absolutePath) {
                file.delete()
            }
        }
    }

    companion object {
        private const val MEDIA_DIR_NAME = "tile_media"
        private const val MUSIC_DIR_NAME = "bg_music"
        private const val WATERMARK_DIR_NAME = "watermark"
        private const val ICON_DIR_NAME = "tile_icons"
        private const val FONT_DIR_NAME = "custom_fonts"
        private const val BACKGROUND_DIR_NAME = "bg_wallpaper"
        private const val APP_ICON_CACHE_DIR_NAME = "app_icon_cache"
        private const val FOCUS_AUDIO_DIR_NAME = "focus_audio"
    }
}
