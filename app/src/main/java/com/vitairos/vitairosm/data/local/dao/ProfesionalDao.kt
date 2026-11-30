package com.vitairos.vitairosm.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vitairos.vitairosm.data.local.entity.ProfesionalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfesionalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(lista: List<ProfesionalEntity>)

    @Query("SELECT * FROM profesionales")
    fun observarTodos(): Flow<List<ProfesionalEntity>>

    @Query("SELECT * FROM profesionales WHERE id = :id")
    suspend fun buscarPorId(id: Long): ProfesionalEntity?

    @Query("SELECT COUNT(*) FROM profesionales")
    suspend fun contar(): Int
}