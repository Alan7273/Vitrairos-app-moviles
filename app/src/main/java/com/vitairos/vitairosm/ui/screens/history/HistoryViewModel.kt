package com.vitairos.vitairosm.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class HistoryUiState(
    val registros: List<CheckInEntity> = emptyList(),
    val semana: List<DiaAnimo> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    checkInRepo: CheckInRepository,
    session: SessionManager
) : ViewModel() {

    val state: StateFlow<HistoryUiState> = session.userId
        .filterNotNull()
        .flatMapLatest { uid ->
            checkInRepo.historial(uid).map { HistoryUiState(it, Resumenes.semana(it)) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())
}