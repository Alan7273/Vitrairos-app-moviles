package com.vitairos.vitairosm.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "checkins",
    foreignKeys = [ForeignKey(
        entity = UsuarioEntity::class,
        parentColumns = ["id"],
        childColumns = ["usuarioId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("usuarioId")]
)
data class CheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val animo: Int,
    val categoria: String? = null,
    val etiquetas: String = "",
    val energia: Int? = null,
    val nota: String = "",
    val actividad: String = "",
    val fecha: Long = System.currentTimeMillis(),
    val actualizadoEn: Long? = null,
    val sincronizado: Boolean = false,
    val remoteId: Long? = null,
    val eliminado: Boolean = false
)