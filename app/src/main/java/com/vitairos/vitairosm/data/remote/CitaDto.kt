package com.vitairos.vitairosm.data.remote

data class CitaDto(
    val id: Long? = null,
    val usuarioEmail: String,
    val profesionalId: Long,
    val fechaHora: Long,
    val motivo: String,
    val estado: String,
    val compartirResumen: Boolean = false,
    val resumenContexto: String? = ""
)