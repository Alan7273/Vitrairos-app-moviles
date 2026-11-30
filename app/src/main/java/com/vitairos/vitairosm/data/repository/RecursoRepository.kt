package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.RecursoDao
import com.vitairos.vitairosm.data.local.entity.RecursoEntity
import kotlinx.coroutines.flow.Flow

class RecursoRepository(private val dao: RecursoDao) {
    fun observarTodos(): Flow<List<RecursoEntity>> = dao.observarTodos()
    suspend fun marcarFavorito(id: Long, favorito: Boolean) = dao.marcarFavorito(id, favorito)
}