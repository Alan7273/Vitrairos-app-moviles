package com.vitairos.vitairosm.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vitairos.vitairosm.data.local.entity.CheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInDao {
    @Insert
    suspend fun insertar(checkIn: CheckInEntity): Long

    @Update
    suspend fun actualizar(checkIn: CheckInEntity)

    @Delete
    suspend fun eliminar(checkIn: CheckInEntity)

    @Query("SELECT * FROM checkins WHERE usuarioId = :usuarioId AND eliminado = 0 ORDER BY fecha DESC")
    fun observarHistorial(usuarioId: Long): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM checkins WHERE id = :id")
    suspend fun buscarPorId(id: Long): CheckInEntity?

    @Query("SELECT COUNT(*) FROM checkins WHERE usuarioId = :usuarioId AND eliminado = 0 AND fecha >= :desde")
    fun contarDesde(usuarioId: Long, desde: Long): Flow<Int>

    @Query("SELECT * FROM checkins WHERE usuarioId = :usuarioId AND eliminado = 0 AND fecha >= :desde ORDER BY fecha ASC")
    fun observarDesde(usuarioId: Long, desde: Long): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM checkins WHERE usuarioId = :usuarioId AND sincronizado = 0 AND eliminado = 0")
    suspend fun pendientes(usuarioId: Long): List<CheckInEntity>

    @Query("SELECT * FROM checkins WHERE usuarioId = :usuarioId AND eliminado = 1")
    suspend fun pendientesEliminar(usuarioId: Long): List<CheckInEntity>

    @Query("SELECT * FROM checkins WHERE usuarioId = :usuarioId")
    suspend fun listaDeUsuario(usuarioId: Long): List<CheckInEntity>
}