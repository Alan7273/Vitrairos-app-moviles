package com.vitairos.vitairosm.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class HomeUiState(
    val alias: String = "",
    val checkInHoy: Boolean = false,
    val racha: Int = 0,
    val pendientes: Int = 0,
    val proximaCita: CitaEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val usuarioRepo: UsuarioRepository,
    private val checkInRepo: CheckInRepository,
    private val citaRepo: CitaRepository,
    session: SessionManager
) : ViewModel() {

    val state: StateFlow<HomeUiState> = session.userId
        .filterNotNull()
        .flatMapLatest { uid ->
            combine(
                usuarioRepo.observar(uid),
                checkInRepo.historial(uid),
                citaRepo.deUsuario(uid)
            ) { usuario, historial, citas ->
                val ahora = System.currentTimeMillis()
                HomeUiState(
                    alias = usuario?.alias ?: "",
                    checkInHoy = historial.any { it.fecha >= FechaUtil.inicioDelDia() },
                    racha = FechaUtil.calcularRacha(historial.map { it.fecha }),
                    pendientes = historial.count { !it.sincronizado },
                    proximaCita = citas
                        .filter { it.estado in Constantes.ESTADOS_ACTIVOS && it.fechaHora >= ahora }
                        .minByOrNull { it.fechaHora }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}