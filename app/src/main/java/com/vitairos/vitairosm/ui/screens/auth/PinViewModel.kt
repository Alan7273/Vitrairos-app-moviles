package com.vitairos.vitairosm.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class PinViewModel(
    private val usuarioRepo: UsuarioRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun verificar(pin: String, onOk: (String) -> Unit) {
        viewModelScope.launch {
            val uid = session.userId.first() ?: return@launch
            val usuario = usuarioRepo.observar(uid).first()
            if (usuario != null && Hash.coincide(pin, usuario.sal, usuario.pin)) {
                _error.value = null
                onOk(usuario.rol)
            } else {
                _error.value = "PIN incorrecto"
            }
        }
    }

    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            session.cerrarSesion()
            onListo()
        }
    }
}