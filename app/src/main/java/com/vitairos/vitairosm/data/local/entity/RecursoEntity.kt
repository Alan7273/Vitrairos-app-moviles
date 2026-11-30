package com.vitairos.vitairosm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recursos")
data class RecursoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val categoria: String,
    val contenido: String,
    val fuente: String = "Contenido de demostración",
    val minutosLectura: Int = 2,
    val favorito: Boolean = false
)