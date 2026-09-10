package com.example.myapplication.model

enum class OrigenPista {
    SPOTIFY,
    SOUNDCLOUD,
    YOUTUBE
}

data class Pista(
    val id: String,
    val titulo: String,
    val artista: String,
    val portadaUrl: String,
    val origen: OrigenPista = OrigenPista.SPOTIFY,
    val previewUrl: String? = null,
    val fileId: String? = null,
    val formatoOriginal: String? = null
)
