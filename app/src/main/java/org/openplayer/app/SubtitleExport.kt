package org.openplayer.app

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import java.io.File

/**
 * Uygulamanın özel klasöründeki altyazıyı kullanıcının görebileceği bir yere kopyalar: önce videonun
 * yanına, yazılamazsa İndirilenler/OpenPlayer klasörüne. Var olan bir dosyanın üstüne asla yazılmaz.
 */
object SubtitleExport {

    private val langSuffix = Regex("\\.([a-z]{2,3}(-[A-Za-z]{2,4})?)$")
    private val onlineSuffix = Regex("_([a-z]{2,3}(-[A-Za-z]{2,4})?)_\\d+$")

    /** İndirilmiş/çevrilmiş dosya adındaki dil kodu ("Film.tr.srt", "Film_tr_123.srt"); yoksa null. */
    fun languageOf(fileName: String): String? {
        val stem = fileName.substringBeforeLast('.')
        return (langSuffix.find(stem) ?: onlineSuffix.find(stem))?.groupValues?.get(1)
    }

    /** "Film.tr.srt", "Film.tr.2.srt", ... */
    fun candidateName(base: String, lang: String?, ext: String, attempt: Int): String =
        base + (if (lang.isNullOrBlank()) "" else ".$lang") + (if (attempt > 1) ".$attempt" else "") + ".$ext"

    /** [dir] içine kopyalar; aynı içerik zaten varsa onu döndürür. Yazılamazsa null. */
    fun copyInto(dir: File, base: String, lang: String?, ext: String, data: ByteArray): File? {
        for (attempt in 1..99) {
            val target = File(dir, candidateName(base, lang, ext, attempt))
            if (target.exists()) {
                if (target.length() == data.size.toLong() && runCatching { target.readBytes().contentEquals(data) }.getOrDefault(false)) return target
                continue
            }
            return try {
                target.writeBytes(data)
                target
            } catch (_: Exception) {
                runCatching { target.delete() }
                null
            }
        }
        return null
    }

    /** Kaydedilen yerin kullanıcıya gösterilecek yolu; hiçbir yere yazılamazsa null. Arka planda çağrılmalı. */
    fun export(context: Context, video: Uri?, source: File, lang: String? = languageOf(source.name)): String? {
        val data = runCatching { source.readBytes() }.getOrNull() ?: return null
        val ext = source.extension.ifBlank { "srt" }.lowercase()
        val base = UriGuard.safeFileName(
            video?.let { SubtitleFiles.displayName(context, it) }?.substringBeforeLast('.')
                ?: source.nameWithoutExtension, 120
        )
        val videoFile = video?.let { SubtitleFiles.pathOf(context, it) }?.let { File(it) }
        val parent = videoFile?.takeIf { it.exists() }?.parentFile
        if (parent != null) {
            // Yan dosyanın adı videonun diskteki adıyla aynı olmalı ki oynatıcılar eşleştirsin.
            copyInto(parent, videoFile.nameWithoutExtension, lang, ext, data)?.let { return it.absolutePath }
        }
        return toDownloads(context, base, lang, ext, data)
    }

    @Suppress("DEPRECATION")
    private fun toDownloads(context: Context, base: String, lang: String?, ext: String, data: ByteArray): String? {
        val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (Build.VERSION.SDK_INT < 29) {
            val dir = File(root, "OpenPlayer")
            if (!dir.isDirectory && !dir.mkdirs()) return null
            return copyInto(dir, base, lang, ext, data)?.absolutePath
        }
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val folder = File(root, "OpenPlayer")
        // Adı kendimiz seçiyoruz: MediaStore çakışmada "Film.srt (1)" yapıp uzantıyı bozuyor.
        for (attempt in 1..99) {
            val name = candidateName(base, lang, ext, attempt)
            val existing = findDownload(context, collection, name)
            if (existing != null) {
                val same = runCatching {
                    resolver.openInputStream(existing)?.use { it.readBytes().contentEquals(data) } ?: false
                }.getOrDefault(false)
                if (same) return File(folder, name).absolutePath
                continue
            }
            if (File(folder, name).exists()) continue
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                // octet-stream: MediaStore adın uzantısını değiştirmez.
                put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/OpenPlayer")
            }
            var item: Uri? = null
            try {
                item = resolver.insert(collection, values) ?: return null
                (resolver.openOutputStream(item) ?: error("no stream")).use { it.write(data) }
                // Başka uygulamaya ait aynı adlı dosya varsa MediaStore adı değiştirir; uzantı bozulduysa sonraki ad.
                val actual = displayNameOf(context, item) ?: name
                if (actual.endsWith(".$ext", ignoreCase = true)) return File(folder, actual).absolutePath
                resolver.delete(item, null, null)
            } catch (_: Exception) {
                item?.let { runCatching { resolver.delete(it, null, null) } }
                return null
            }
        }
        return null
    }

    private fun findDownload(context: Context, collection: Uri, name: String): Uri? = runCatching {
        context.contentResolver.query(
            collection, arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
            arrayOf(name, Environment.DIRECTORY_DOWNLOADS + "/OpenPlayer/"), null
        )?.use { c -> if (c.moveToFirst()) android.content.ContentUris.withAppendedId(collection, c.getLong(0)) else null }
    }.getOrNull()

    private fun displayNameOf(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
    }.getOrNull()
}
