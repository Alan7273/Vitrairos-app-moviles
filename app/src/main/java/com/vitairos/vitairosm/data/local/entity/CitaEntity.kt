package com.vitairos.vitairosm.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "citas",
    foreignKeys = [
        ForeignKey(UsuarioEntity::class, ["id"], ["usuarioId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ProfesionalEntity::class, ["id"], ["profesionalId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("usuarioId"), Index("profesionalId")]
)
data class CitaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val profesionalId: Long,
    val fechaHora: Long,
    val motivo: String,
    val estado: String = "SOLICITADA", // SOLICITADA, CONFIRMADA, REPROGRAMADA, CANCELADA, REALIZADA
    val compartirResumen: Boolean = false,
    val resumenContexto: String = "",
    val sincronizado: Boolean = false,
    val remoteId: Long? = null
)