package com.vitairos.vitairosm.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class ChatMessage(val esUsuario: Boolean, val texto: String)

data class ChatUiState(
    val mensajes: List<ChatMessage>,
    val nodo: ChatNode,
    val crisis: Boolean = false,
    val mostrarLimites: Boolean = false
)

class ChatViewModel(private val session: SessionManager) : ViewModel() {
    private val inicio = ChatArbol.nodo(ChatArbol.INICIO)
    private val _state = MutableStateFlow(ChatUiState(listOf(ChatMessage(false, inicio.texto)), inicio))
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            if (!session.chatLimitesVistos.first()) _state.update { it.copy(mostrarLimites = true) }
        }
    }

    fun aceptarLimites() {
        viewModelScope.launch {
            session.marcarChatLimites()
            _state.update { it.copy(mostrarLimites = false) }
        }
    }

    fun elegir(op: Opcion) {
        val destino = ChatArbol.nodo(op.destino)
        _state.update {
            it.copy(mensajes = it.mensajes + ChatMessage(true, op.label) + ChatMessage(false, destino.texto), nodo = destino)
        }
    }

    fun enviarTexto(texto: String) {
        val t = texto.trim()
        if (t.isEmpty()) return
        if (CrisisDetector.detectar(t)) {
            _state.update { it.copy(crisis = true) }
            return
        }
        _state.update {
            it.copy(
                mensajes = it.mensajes + ChatMessage(true, t) +
                        ChatMessage(false, "Gracias por compartirlo. Si te sirve, puedes elegir una de estas opciones para seguir."),
                nodo = inicio
            )
        }
    }

    fun consumirCrisis() = _state.update { it.copy(crisis = false) }
    fun reiniciar() = _state.update { ChatUiState(listOf(ChatMessage(false, inicio.texto)), inicio) }
}