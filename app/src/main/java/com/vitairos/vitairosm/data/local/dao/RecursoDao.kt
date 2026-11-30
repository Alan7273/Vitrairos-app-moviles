package com.vitairos.vitairosm.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vitairos.vitairosm.data.local.entity.RecursoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecursoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(lista: List<RecursoEntity>)

    @Query("SELECT * FROM recursos ORDER BY titulo")
    fun observarTodos(): Flow<List<RecursoEntity>>

    @Query("SELECT * FROM recursos WHERE favorito = 1")
    fun observarFavoritos(): Flow<List<RecursoEntity>>

    @Query("UPDATE recursos SET favorito = :favorito WHERE id = :id")
    suspend fun marcarFavorito(id: Long, favorito: Boolean)

    @Query("SELECT COUNT(*) FROM recursos")
    suspend fun contar(): Int
}