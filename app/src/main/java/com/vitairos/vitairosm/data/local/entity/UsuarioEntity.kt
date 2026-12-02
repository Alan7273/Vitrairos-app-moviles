package com.vitairos.vitairosm.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios", indices = [Index(value = ["email"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alias: String,
    val email: String,
    val password: String,            // hash SHA-256 con sal
    val sal: String = "",
    val rol: String,
    val contactoNombre: String,
    val contactoTelefono: String,
    val avatar: String = "",
    val fechaInicio: Long = System.currentTimeMillis(),
    val objetivo: String = "",
    val horaRecordatorio: String = "20:00",
    val recordatorioActivo: Boolean = true,
    val pinActivo: Boolean = false,
    val pin: String = ""             // hash SHA-256 con sal (la misma sal del usuario)
)