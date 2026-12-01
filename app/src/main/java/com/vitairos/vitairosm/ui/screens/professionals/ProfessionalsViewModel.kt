package com.vitairos.vitairosm.ui.screens.professionals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class ProfesionalesUiState(
    val query: String = "",
    val area: String? = null,
    val lista: List<ProfesionalEntity> = emptyList()
)

class ProfessionalsViewModel(repo: ProfesionalRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val area = MutableStateFlow<String?>(null)

    val state: StateFlow<ProfesionalesUiState> = combine(repo.observarTodos(), query, area) { lista, q, a ->
        ProfesionalesUiState(
            q, a,
            lista.filter { p ->
                (q.isBlank() || p.nombre.contains(q, true) || p.especialidades.contains(q, true) || p.rol.contains(q, true)) &&
                        (a == null || p.especialidades.contains(a, true))
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfesionalesUiState())

    fun setQuery(q: String) { query.value = q }
    fun setArea(a: String?) { area.value = if (area.value == a) null else a }
}