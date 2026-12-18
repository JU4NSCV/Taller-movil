package com.example.movil_androidstudio.features.medidores

data class Medidor(
    val id: Long = 0L,
    val codigo: String,
    val consumo: Double,
    val barrio: String,
    val latitud: Double,
    val longitud: Double,
    val fecha: String,
)
