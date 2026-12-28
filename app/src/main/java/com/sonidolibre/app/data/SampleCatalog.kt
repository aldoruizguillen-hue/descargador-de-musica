package com.sonidolibre.app.data

import com.sonidolibre.app.model.RemoteTrack

/**
 * Catálogo de demostración con enlaces de audio libres de derechos (Creative Commons / dominio público).
 * Puedes reemplazar esta fuente por una consulta Retrofit a la API pública de Jamendo o Internet Archive.
 */
object SampleCatalog {
    val tracks: List<RemoteTrack> = listOf(
        RemoteTrack(
            id = "cc-1",
            title = "SoundHelix Song 1",
            artist = "T. Schürger (SoundHelix)",
            license = "Libre para pruebas",
            durationLabel = "6:12",
            downloadUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
        ),
        RemoteTrack(
            id = "cc-2",
            title = "SoundHelix Song 2",
            artist = "T. Schürger (SoundHelix)",
            license = "Libre para pruebas",
            durationLabel = "7:05",
            downloadUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
        ),
        RemoteTrack(
            id = "cc-3",
            title = "SoundHelix Song 3",
            artist = "T. Schürger (SoundHelix)",
            license = "Libre para pruebas",
            durationLabel = "5:44",
            downloadUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
        ),
        RemoteTrack(
            id = "cc-4",
            title = "SoundHelix Song 8",
            artist = "T. Schürger (SoundHelix)",
            license = "Libre para pruebas",
            durationLabel = "5:25",
            downloadUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3"
        )
    )
}
