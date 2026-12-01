package com.vitairos.vitairosm.ui.screens.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class ResourcesUiState(
    val query: String = "",
    val categoria: String? = null,
    val soloFav: Boolean = false,
    val categorias: List<String> = emptyList(),
    val lista: List<RecursoEntity> = emptyList()
)

class ResourcesViewModel(private val repo: RecursoRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val categoria = MutableStateFlow<String?>(null)
    private val soloFav = MutableStateFlow(false)

    val state: StateFlow<ResourcesUiState> = combine(repo.observarTodos(), query, categoria, soloFav) { todos, q, c, f ->
        ResourcesUiState(
            q, c, f, todos.map { it.categoria }.distinct(),
            todos.filter { r ->
                (q.isBlank() || r.titulo.contains(q, true) || r.contenido.contains(q, true)) &&
                        (c == null || r.categoria == c) && (!f || r.favorito)
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResourcesUiState())

    fun setQuery(q: String) { query.value = q }
    fun setCategoria(c: String?) { categoria.value = if (categoria.value == c) null else c }
    fun toggleSoloFav() { soloFav.value = !soloFav.value }
    fun toggleFavorito(r: RecursoEntity) { viewModelScope.launch { repo.marcarFavorito(r.id, !r.favorito) } }
}