package com.sonidolibre.app.model

import android.net.Uri

data class RemoteTrack(
    val id: String,
    val title: String,
    val artist: String,
    val license: String,
    val durationLabel: String,
    val downloadUrl: String
)

data class LocalTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val contentUri: Uri
)

enum class AppTab(val label: String) {
    DOWNLOAD("Descargar"),
    CATALOG("Catálogo Libre"),
    LIBRARY("Mi Música")
}
