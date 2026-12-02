package com.vitairos.vitairosm.ui.screens.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class CheckInUiState(
    val animo: Int = 0,
    val categoria: String? = null,
    val etiquetas: Set<String> = emptySet(),
    val energia: Int? = null,
    val nota: String = "",
    val actividad: String = "",
    val editandoId: Long? = null,
    val guardado: Boolean = false,
    val crisis: Boolean = false,
    val error: String? = null
)

class CheckInViewModel(
    private val checkInRepo: CheckInRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(CheckInUiState())
    val state: StateFlow<CheckInUiState> = _state.asStateFlow()
    private var iniciado = false

    fun iniciar(id: Long) {
        if (iniciado) return
        iniciado = true
        if (id > 0) {
            viewModelScope.launch {
                checkInRepo.obtener(id)?.let { c ->
                    _state.value = CheckInUiState(
                        animo = c.animo, categoria = c.categoria,
                        etiquetas = c.etiquetas.split(",").filter { it.isNotBlank() }.toSet(),
                        energia = c.energia, nota = c.nota, actividad = c.actividad, editandoId = c.id
                    )
                }
            }
        }
    }

    fun setAnimo(n: Int) = _state.update { it.copy(animo = n, error = null) }
    fun setCategoria(c: String) = _state.update { it.copy(categoria = if (it.categoria == c) null else c) }
    fun toggleEtiqueta(e: String) = _state.update {
        it.copy(etiquetas = if (e in it.etiquetas) it.etiquetas - e else it.etiquetas + e)
    }
    fun setEnergia(n: Int) = _state.update { it.copy(energia = if (it.energia == n) null else n) }
    fun setNota(t: String) = _state.update { it.copy(nota = t.take(2000)) }
    fun setActividad(t: String) = _state.update { it.copy(actividad = t.take(500)) }
    fun consumirCrisis() = _state.update { it.copy(crisis = false) }

    fun guardar() {
        val s = _state.value
        if (s.animo !in 1..5) {
            _state.update { it.copy(error = "Elige cómo te sientes para guardar") }
            return
        }
        viewModelScope.launch {
            val uid = session.userId.first() ?: return@launch
            val crisis = CrisisDetector.detectar(s.nota + " " + s.actividad)
            val etiquetas = s.etiquetas.joinToString(",")
            if (s.editandoId != null) {
                val original = checkInRepo.obtener(s.editandoId) ?: return@launch
                checkInRepo.editar(
                    original.copy(
                        animo = s.animo, categoria = s.categoria, etiquetas = etiquetas,
                        energia = s.energia, nota = s.nota.trim(), actividad = s.actividad.trim()
                    )
                )
            } else {
                checkInRepo.guardar(
                    CheckInEntity(
                        usuarioId = uid, animo = s.animo, categoria = s.categoria, etiquetas = etiquetas,
                        energia = s.energia, nota = s.nota.trim(), actividad = s.actividad.trim()
                    )
                )
            }
            _state.update { it.copy(guardado = true, crisis = crisis, error = null) }
        }
    }

    fun eliminar(onListo: () -> Unit) {
        val id = _state.value.editandoId ?: return
        viewModelScope.launch {
            checkInRepo.obtener(id)?.let { checkInRepo.eliminar(it) }
            onListo()
        }
    }
}