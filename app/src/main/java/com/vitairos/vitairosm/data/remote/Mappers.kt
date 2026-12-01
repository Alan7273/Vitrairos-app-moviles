package com.vitairos.vitairosm.data.remote

import com.vitairos.vitairosm.data.local.entity.CheckInEntity
import com.vitairos.vitairosm.data.local.entity.CitaEntity

fun CheckInEntity.aDto(email: String) = CheckInDto(
    id = remoteId, usuarioEmail = email, animo = animo, categoria = categoria,
    etiquetas = etiquetas, energia = energia, nota = nota, actividad = actividad,
    fecha = fecha, actualizadoEn = actualizadoEn
)

fun CheckInDto.aEntity(usuarioId: Long) = CheckInEntity(
    usuarioId = usuarioId, animo = animo, categoria = categoria,
    etiquetas = etiquetas ?: "", energia = energia, nota = nota ?: "", actividad = actividad ?: "",
    fecha = fecha, actualizadoEn = actualizadoEn, sincronizado = true, remoteId = id
)

fun CitaEntity.aDto(email: String) = CitaDto(
    id = remoteId, usuarioEmail = email, profesionalId = profesionalId, fechaHora = fechaHora,
    motivo = motivo, estado = estado, compartirResumen = compartirResumen, resumenContexto = resumenContexto
)

fun CitaDto.aEntity(usuarioId: Long) = CitaEntity(
    usuarioId = usuarioId, profesionalId = profesionalId, fechaHora = fechaHora, motivo = motivo,
    estado = estado, compartirResumen = compartirResumen, resumenContexto = resumenContexto ?: "",
    sincronizado = true, remoteId = id
)