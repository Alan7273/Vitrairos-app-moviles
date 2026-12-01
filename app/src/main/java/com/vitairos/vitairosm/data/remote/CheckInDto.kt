package com.vitairos.vitairosm.data.remote

data class CheckInDto(
    val id: Long? = null,
    val usuarioEmail: String,
    val animo: Int,
    val categoria: String? = null,
    val etiquetas: String? = "",
    val energia: Int? = null,
    val nota: String? = "",
    val actividad: String? = "",
    val fecha: Long,
    val actualizadoEn: Long? = null
)