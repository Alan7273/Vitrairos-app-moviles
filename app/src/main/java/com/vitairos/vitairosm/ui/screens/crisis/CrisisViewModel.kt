package com.vitairos.vitairosm.ui.screens.crisis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class Contacto(val nombre: String, val telefono: String)

@OptIn(ExperimentalCoroutinesApi::class)
class CrisisViewModel(usuarioRepo: UsuarioRepository, session: SessionManager) : ViewModel() {
    val contacto: StateFlow<Contacto?> = session.userId
        .filterNotNull()
        .flatMapLatest { usuarioRepo.observar(it) }
        .map { u -> u?.let { Contacto(it.contactoNombre, it.contactoTelefono) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}