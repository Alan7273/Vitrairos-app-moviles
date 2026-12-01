package com.vitairos.vitairosm.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class AuthUiState(val cargando: Boolean = false, val error: String? = null)

class AuthViewModel(
    private val usuarioRepo: UsuarioRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, pass: String, onExito: (String) -> Unit) {
        if (!Validaciones.emailValido(email)) { _state.update { it.copy(error = "Ingresa un correo válido") }; return }
        if (pass.isBlank()) { _state.update { it.copy(error = "Ingresa tu contraseña") }; return }
        autenticar(email, pass, onExito)
    }

    fun loginDemo(profesional: Boolean, onExito: (String) -> Unit) {
        if (profesional) autenticar(Constantes.PROF_EMAIL, Constantes.PROF_PASS, onExito)
        else autenticar(Constantes.DEMO_EMAIL, Constantes.DEMO_PASS, onExito)
    }

    private fun autenticar(email: String, pass: String, onExito: (String) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            val usuario = usuarioRepo.login(email, pass)
            if (usuario == null) {
                _state.update { it.copy(cargando = false, error = "Correo o contraseña incorrectos") }
            } else {
                session.iniciarSesion(usuario.id)
                _state.update { it.copy(cargando = false) }
                onExito(usuario.rol)
            }
        }
    }

    fun registrar(
        alias: String, email: String, pass: String, rol: String,
        contactoNombre: String, contactoTel: String, onExito: (String) -> Unit
    ) {
        val error = when {
            alias.isBlank() -> "Escribe un alias o nombre de preferencia"
            !Validaciones.emailValido(email) -> "Ingresa un correo válido"
            !Validaciones.passwordValida(pass) -> "La contraseña debe tener al menos 6 caracteres"
            rol == Constantes.ROL_USUARIO && contactoNombre.isBlank() -> "Indica el nombre de tu persona de confianza"
            rol == Constantes.ROL_USUARIO && !Validaciones.telefonoValido(contactoTel) ->
                "Ingresa un teléfono válido para tu persona de confianza"
            else -> null
        }
        if (error != null) { _state.update { it.copy(error = error) }; return }

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            val resultado = usuarioRepo.registrar(
                UsuarioEntity(
                    alias = alias.trim(), email = email, password = pass, rol = rol,
                    contactoNombre = contactoNombre.trim(), contactoTelefono = contactoTel.trim()
                )
            )
            resultado
                .onSuccess { id ->
                    session.iniciarSesion(id)
                    _state.update { it.copy(cargando = false) }
                    onExito(rol)
                }
                .onFailure { e -> _state.update { it.copy(cargando = false, error = e.message) } }
        }
    }
}