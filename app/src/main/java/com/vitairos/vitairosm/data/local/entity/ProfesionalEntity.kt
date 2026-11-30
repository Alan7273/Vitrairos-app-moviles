package com.vitairos.vitairosm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profesionales")
data class ProfesionalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val rol: String,              // "Psicólogo", "Tutor de bienestar"
    val especialidades: String,   // separadas por coma
    val descripcion: String,
    val modalidad: String = "Online",
    val disponibilidad: String,   // "Lun y Mié 15:00 a 19:00"
    val avatar: String = ""
)