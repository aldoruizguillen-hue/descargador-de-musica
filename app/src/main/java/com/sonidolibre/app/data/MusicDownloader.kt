package com.sonidolibre.app.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import java.util.Locale

class MusicDownloader(private val context: Context) {

    private val downloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    private val allowedExtensions = setOf("mp3", "m4a", "ogg", "wav", "flac", "aac")

    /**
     * Valida la URL y encola la descarga en Music/SonidoLibre usando DownloadManager.
     * Devuelve el ID de descarga o lanza IllegalArgumentException si la URL no es válida.
     */
    fun enqueueDownload(url: String, customTitle: String? = null): Long {
        val trimmedUrl = url.trim()
        require(trimmedUrl.startsWith("https://", ignoreCase = true) ||
                trimmedUrl.startsWith("http://", ignoreCase = true)) {
            "La URL debe comenzar con https:// o http://"
        }

        val uri = Uri.parse(trimmedUrl)
        val rawExtension = MimeTypeMap.getFileExtensionFromUrl(trimmedUrl)
            .lowercase(Locale.ROOT)
        val extension = if (rawExtension in allowedExtensions) rawExtension else "mp3"

        val baseName = sanitizeFileName(
            customTitle?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringBeforeLast('.')
                ?: "pista_${System.currentTimeMillis()}"
        )
        val fileName = "$baseName.$extension"
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "audio/mpeg"

        val request = DownloadManager.Request(uri).apply {
            setTitle(customTitle?.takeIf { it.isNotBlank() } ?: fileName)
            setDescription("Descargando audio en Music/SonidoLibre")
            setMimeType(mimeType)
            setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )
            setAllowedOverMetered(true)
            setAllowedOverRoaming(false)
            setDestinationInExternalPublicDir(
                Environment.DIRECTORY_MUSIC,
                "SonidoLibre/$fileName"
            )
        }

        return downloadManager.enqueue(request)
    }

    private fun sanitizeFileName(input: String): String {
        return input
            .replace(Regex("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ _-]"), "_")
            .trim()
            .ifBlank { "audio_${System.currentTimeMillis()}" }
            .take(64)
    }
}
