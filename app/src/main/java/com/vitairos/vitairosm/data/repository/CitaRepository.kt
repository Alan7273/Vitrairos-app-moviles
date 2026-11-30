package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.CitaDao
import com.vitairos.vitairosm.data.local.entity.CitaEntity
import com.vitairos.vitairosm.util.Constantes
import kotlinx.coroutines.flow.Flow

class CitaRepository(private val dao: CitaDao) {
    fun deUsuario(usuarioId: Long): Flow<List<CitaEntity>> = dao.observarDeUsuario(usuarioId)
    fun todas(): Flow<List<CitaEntity>> = dao.observarTodas()

    suspend fun agendar(cita: CitaEntity): Long =
        dao.insertar(cita.copy(estado = Constantes.ESTADO_SOLICITADA))

    suspend fun cancelar(cita: CitaEntity) = dao.actualizar(cita.copy(estado = Constantes.ESTADO_CANCELADA))

    suspend fun reprogramar(cita: CitaEntity, nuevaFecha: Long) =
        dao.actualizar(cita.copy(fechaHora = nuevaFecha, estado = Constantes.ESTADO_REPROGRAMADA))

    suspend fun cambiarEstado(cita: CitaEntity, estado: String) = dao.actualizar(cita.copy(estado = estado))
}