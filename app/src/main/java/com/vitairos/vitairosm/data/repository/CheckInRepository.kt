package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.CheckInDao
import com.vitairos.vitairosm.data.local.entity.CheckInEntity
import com.vitairos.vitairosm.util.FechaUtil
import kotlinx.coroutines.flow.Flow

class CheckInRepository(private val dao: CheckInDao) {
    fun historial(usuarioId: Long): Flow<List<CheckInEntity>> = dao.observarHistorial(usuarioId)
    fun ultimos7Dias(usuarioId: Long): Flow<List<CheckInEntity>> =
        dao.observarDesde(usuarioId, FechaUtil.haceDias(6))

    suspend fun obtener(id: Long): CheckInEntity? = dao.buscarPorId(id)

    suspend fun guardar(checkIn: CheckInEntity): Long {
        require(checkIn.animo in 1..5) { "El ánimo debe estar entre 1 y 5" }
        return dao.insertar(checkIn)
    }

    suspend fun editar(checkIn: CheckInEntity) =
        dao.actualizar(checkIn.copy(actualizadoEn = System.currentTimeMillis(), sincronizado = false))

    suspend fun eliminar(checkIn: CheckInEntity) = dao.eliminar(checkIn)
}