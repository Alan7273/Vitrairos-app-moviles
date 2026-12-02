package com.vitairos.vitairosm.ui.screens.professionals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class BookingUiState(
    val profesional: ProfesionalEntity? = null,
    val slots: List<Long> = emptyList(),
    val slotElegido: Long? = null,
    val motivo: String = "",
    val compartir: Boolean = false,
    val resumen: String = "",
    val enResumen: Boolean = false,
    val confirmada: Boolean = false,
    val error: String? = null
)

class BookingViewModel(
    private val profRepo: ProfesionalRepository,
    private val citaRepo: CitaRepository,
    private val checkInRepo: CheckInRepository,
    private val usuarioRepo: UsuarioRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(BookingUiState())
    val state: StateFlow<BookingUiState> = _state.asStateFlow()

    fun cargar(id: Long) {
        if (_state.value.profesional?.id == id) return
        viewModelScope.launch {
            val p = profRepo.obtener(id)
            _state.update { it.copy(profesional = p, slots = FechaUtil.generarBloques()) }
        }
    }

    fun elegirSlot(ms: Long) = _state.update { it.copy(slotElegido = ms, error = null) }
    fun setMotivo(m: String) = _state.update { it.copy(motivo = m.take(500), error = null) }
    fun setCompartir(v: Boolean) = _state.update { it.copy(compartir = v) }
    fun volverAEditar() = _state.update { it.copy(enResumen = false) }

    fun irAResumen() {
        val s = _state.value
        when {
            s.slotElegido == null -> _state.update { it.copy(error = "Elige un bloque horario") }
            s.motivo.isBlank() -> _state.update { it.copy(error = "Cuéntanos brevemente el motivo de la consulta") }
            else -> viewModelScope.launch {
                val uid = session.userId.first() ?: return@launch
                val alias = usuarioRepo.observar(uid).first()?.alias ?: ""
                val registros = checkInRepo.ultimos7Dias(uid).first()
                _state.update {
                    it.copy(enResumen = true, error = null, resumen = Resumenes.contexto(alias, registros, s.motivo.trim()))
                }
            }
        }
    }

    fun confirmar() {
        val s = _state.value
        val p = s.profesional ?: return
        val slot = s.slotElegido ?: return
        viewModelScope.launch {
            val uid = session.userId.first() ?: return@launch
            citaRepo.agendar(
                CitaEntity(
                    usuarioId = uid, profesionalId = p.id, fechaHora = slot, motivo = s.motivo.trim(),
                    compartirResumen = s.compartir, resumenContexto = if (s.compartir) s.resumen else ""
                )
            )
            _state.update { it.copy(confirmada = true) }
        }
    }
}