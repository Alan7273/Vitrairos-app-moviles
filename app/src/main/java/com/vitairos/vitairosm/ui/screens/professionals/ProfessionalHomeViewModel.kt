package com.vitairos.vitairosm.ui.screens.professionals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class CitaPanel(val cita: CitaEntity, val persona: String, val profesional: String)

class ProfessionalHomeViewModel(
    private val citaRepo: CitaRepository,
    profRepo: ProfesionalRepository,
    usuarioRepo: UsuarioRepository
) : ViewModel() {

    val citas: StateFlow<List<CitaPanel>> =
        combine(citaRepo.todas(), usuarioRepo.todos(), profRepo.observarTodos()) { lista, usuarios, profs ->
            val u = usuarios.associateBy { it.id }
            val p = profs.associateBy { it.id }
            lista.map { CitaPanel(it, u[it.usuarioId]?.alias ?: "Persona", p[it.profesionalId]?.nombre ?: "Profesional") }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun confirmar(c: CitaEntity) { viewModelScope.launch { citaRepo.cambiarEstado(c, Constantes.ESTADO_CONFIRMADA) } }
    fun realizada(c: CitaEntity) { viewModelScope.launch { citaRepo.cambiarEstado(c, Constantes.ESTADO_REALIZADA) } }
}