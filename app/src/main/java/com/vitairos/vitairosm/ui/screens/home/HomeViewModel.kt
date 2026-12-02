package com.vitairos.vitairosm.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.domain.model.Clima
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class HomeUiState(
    val alias: String = "",
    val checkInHoy: Boolean = false,
    val racha: Int = 0,
    val pendientes: Int = 0,
    val proximaCita: CitaEntity? = null,
    val sincronizando: Boolean = false,
    val sinConexion: Boolean = false,
    val clima: Clima? = null,
    val climaError: Boolean = false
)

private data class Extra(
    val sincronizando: Boolean = false,
    val sinConexion: Boolean = false,
    val clima: Clima? = null,
    val climaError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val usuarioRepo: UsuarioRepository,
    private val checkInRepo: CheckInRepository,
    private val citaRepo: CitaRepository,
    private val climaRepo: ClimaRepository,
    private val session: SessionManager
) : ViewModel() {

    private val extra = MutableStateFlow(Extra())

    val state: StateFlow<HomeUiState> = session.userId
        .filterNotNull()
        .flatMapLatest { uid ->
            combine(
                usuarioRepo.observar(uid),
                checkInRepo.historial(uid),
                citaRepo.deUsuario(uid),
                extra
            ) { usuario, historial, citas, ex ->
                val ahora = System.currentTimeMillis()
                HomeUiState(
                    alias = usuario?.alias ?: "",
                    checkInHoy = historial.any { it.fecha >= FechaUtil.inicioDelDia() },
                    racha = FechaUtil.calcularRacha(historial.map { it.fecha }),
                    pendientes = historial.count { !it.sincronizado } + citas.count { !it.sincronizado },
                    proximaCita = citas
                        .filter { it.estado in Constantes.ESTADOS_ACTIVOS && it.fechaHora >= ahora }
                        .minByOrNull { it.fechaHora },
                    sincronizando = ex.sincronizando,
                    sinConexion = ex.sinConexion,
                    clima = ex.clima,
                    climaError = ex.climaError
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun sincronizar() {
        if (extra.value.sincronizando) return
        viewModelScope.launch {
            val uid = session.userId.first() ?: return@launch
            extra.update { it.copy(sincronizando = true) }
            val okCheckIns = checkInRepo.sincronizar(uid)
            val okCitas = citaRepo.sincronizar(uid)
            extra.update { it.copy(sincronizando = false, sinConexion = !(okCheckIns && okCitas)) }
        }
    }

    fun cargarClima() {
        viewModelScope.launch {
            climaRepo.obtener()
                .onSuccess { c -> extra.update { it.copy(clima = c, climaError = false) } }
                .onFailure { extra.update { it.copy(climaError = true) } }
        }
    }
}