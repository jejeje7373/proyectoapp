package com.example.myapplication.model

data class Playlist(
    val id: String,
    val nombre: String,
    val creador: String,
    val cantidadPistas: Int,
    val portadaUrl: String,
    val origen: OrigenPista
)