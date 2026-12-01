package com.vitairos.vitairosm.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vitairos.vitairosm.data.local.entity.CitaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {
    @Insert
    suspend fun insertar(cita: CitaEntity): Long

    @Update
    suspend fun actualizar(cita: CitaEntity)

    @Query("SELECT * FROM citas WHERE usuarioId = :usuarioId ORDER BY fechaHora ASC")
    fun observarDeUsuario(usuarioId: Long): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas WHERE id = :id")
    suspend fun buscarPorId(id: Long): CitaEntity?

    // Para que el perfil profesional vea las citas que le asignaron
    @Query("SELECT * FROM citas WHERE profesionalId = :profesionalId ORDER BY fechaHora ASC")
    fun observarDeProfesional(profesionalId: Long): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas ORDER BY fechaHora ASC")
    fun observarTodas(): Flow<List<CitaEntity>>

    @Query("SELECT * FROM citas WHERE usuarioId = :usuarioId AND sincronizado = 0")
    suspend fun pendientes(usuarioId: Long): List<CitaEntity>

    @Query("SELECT * FROM citas WHERE usuarioId = :usuarioId")
    suspend fun listaDeUsuario(usuarioId: Long): List<CitaEntity>
}