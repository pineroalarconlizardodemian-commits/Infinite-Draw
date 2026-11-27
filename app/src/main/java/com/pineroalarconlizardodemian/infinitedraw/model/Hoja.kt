package com.pineroalarconlizardodemian.infinitedraw.model

import java.util.UUID

data class Hoja(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String = "Hoja sin título",
    val trazos: List<Trazo> = emptyList()
)

data class Trazo(
    val puntos: List<Punto> = emptyList(),
    val color: Int = 0xFF000000.toInt(),
    val grosor: Float = 4f
)

data class Punto(val x: Float, val y: Float)
