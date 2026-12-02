package com.vitairos.vitairosm.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val usuarioRepo: UsuarioRepository,
    private val session: SessionManager
) : ViewModel() {

    val usuario: StateFlow<UsuarioEntity?> = session.userId
        .filterNotNull()
        .flatMapLatest { usuarioRepo.observar(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun modificar(cambio: (UsuarioEntity) -> UsuarioEntity) {
        viewModelScope.launch {
            val u = usuario.value ?: return@launch
            usuarioRepo.actualizar(cambio(u))
        }
    }

    fun guardarPerfil(alias: String, objetivo: String, avatar: String) =
        modificar { it.copy(alias = alias.trim(), objetivo = objetivo.trim(), avatar = avatar) }

    fun setRecordatorio(activo: Boolean) = modificar { it.copy(recordatorioActivo = activo) }

    fun setHora(hora: String): Boolean {
        if (!Validaciones.horaValida(hora)) return false
        modificar { it.copy(horaRecordatorio = hora) }
        return true
    }

    fun activarPin(pin: String): Boolean {
        if (!Validaciones.pinValido(pin)) return false
        modificar { it.copy(pinActivo = true, pin = Hash.sha256(pin, it.sal)) }
        return true
    }

    fun desactivarPin() = modificar { it.copy(pinActivo = false, pin = "") }

    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            session.cerrarSesion()
            onListo()
        }
    }
}