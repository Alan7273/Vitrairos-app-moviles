package com.vitairos.vitairosm.ui.screens.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class CitaItem(val cita: CitaEntity, val profesional: String)

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentsViewModel(
    private val citaRepo: CitaRepository,
    profRepo: ProfesionalRepository,
    session: SessionManager
) : ViewModel() {

    val bloques: List<Long> = FechaUtil.generarBloques()

    val citas: StateFlow<List<CitaItem>> = session.userId
        .filterNotNull()
        .flatMapLatest { uid ->
            combine(citaRepo.deUsuario(uid), profRepo.observarTodos()) { lista, profs ->
                val m = profs.associateBy { it.id }
                lista.map { CitaItem(it, m[it.profesionalId]?.nombre ?: "Profesional") }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun cancelar(c: CitaEntity) { viewModelScope.launch { citaRepo.cancelar(c) } }
    fun reprogramar(c: CitaEntity, nuevaFecha: Long) { viewModelScope.launch { citaRepo.reprogramar(c, nuevaFecha) } }
}