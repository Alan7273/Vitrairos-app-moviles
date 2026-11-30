package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.ProfesionalDao
import com.vitairos.vitairosm.data.local.entity.ProfesionalEntity
import kotlinx.coroutines.flow.Flow

class ProfesionalRepository(private val dao: ProfesionalDao) {
    fun observarTodos(): Flow<List<ProfesionalEntity>> = dao.observarTodos()
    suspend fun obtener(id: Long): ProfesionalEntity? = dao.buscarPorId(id)
}