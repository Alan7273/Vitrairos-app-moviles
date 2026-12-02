package com.vitairos.vitairosm

import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.util.Constantes
import com.vitairos.vitairosm.util.FechaUtil

object TestData {
    fun usuario(
        id: Long = 1, alias: String = "Ana", rol: String = Constantes.ROL_USUARIO,
        pin: String = "", pinActivo: Boolean = false
    ) = UsuarioEntity(
        id = id, alias = alias, email = "ana@mail.cl", password = "123456", rol = rol,
        contactoNombre = "Mamá", contactoTelefono = "+56912345678", pinActivo = pinActivo, pin = pin
    )

    fun checkIn(
        id: Long = 1, usuarioId: Long = 1, animo: Int = 3, fecha: Long = System.currentTimeMillis(),
        sincronizado: Boolean = false, remoteId: Long? = null,
        categoria: String? = "Trabajo", etiquetas: String = "Calma"
    ) = CheckInEntity(
        id = id, usuarioId = usuarioId, animo = animo, categoria = categoria, etiquetas = etiquetas,
        energia = 3, nota = "nota", actividad = "", fecha = fecha,
        sincronizado = sincronizado, remoteId = remoteId
    )

    fun cita(
        id: Long = 1, usuarioId: Long = 1, profesionalId: Long = 2,
        fechaHora: Long = System.currentTimeMillis() + FechaUtil.DIA_MS,
        estado: String = Constantes.ESTADO_SOLICITADA,
        sincronizado: Boolean = false, remoteId: Long? = null
    ) = CitaEntity(
        id = id, usuarioId = usuarioId, profesionalId = profesionalId, fechaHora = fechaHora,
        motivo = "Motivo", estado = estado, sincronizado = sincronizado, remoteId = remoteId
    )

    fun profesional(id: Long = 2, nombre: String = "Dra. Test", especialidades: String = "Estrés, Sueño") =
        ProfesionalEntity(
            id = id, nombre = nombre, rol = "Psicóloga", especialidades = especialidades,
            descripcion = "Perfil ficticio", disponibilidad = "Lun 10:00"
        )

    fun recurso(id: Long, titulo: String, categoria: String, favorito: Boolean = false) =
        RecursoEntity(id = id, titulo = titulo, categoria = categoria, contenido = "texto de $titulo", favorito = favorito)
}
