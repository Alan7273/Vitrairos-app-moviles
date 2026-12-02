package com.vitairos.vitairosm.ui.screens.chat
import com.vitairos.vitairosm.MainDispatcherRule
import com.vitairos.vitairosm.TestData
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val session = mockk<SessionManager>()

    private fun crearVm(limitesVistos: Boolean = false): ChatViewModel {
        every { session.chatLimitesVistos } returns flowOf(limitesVistos)
        coEvery { session.marcarChatLimites() } just Runs
        return ChatViewModel(session)
    }

    @Test fun primera_vez_muestra_los_limites() {
        val vm = crearVm(false)
        assertTrue(vm.state.value.mostrarLimites)
        vm.aceptarLimites()
        coVerify { session.marcarChatLimites() }
        assertFalse(vm.state.value.mostrarLimites)
    }
    @Test fun si_ya_los_vio_no_los_muestra() {
        assertFalse(crearVm(true).state.value.mostrarLimites)
    }
    @Test fun inicia_con_mensaje_de_bienvenida() {
        val s = crearVm(true).state.value
        assertEquals(1, s.mensajes.size)
        assertFalse(s.mensajes[0].esUsuario)
        assertEquals(ChatArbol.INICIO, s.nodo.id)
    }
    @Test fun elegir_opcion_avanza_el_arbol() {
        val vm = crearVm(true)
        vm.elegir(Opcion("Siento estrés", "estres"))
        val s = vm.state.value
        assertEquals(3, s.mensajes.size)
        assertTrue(s.mensajes[1].esUsuario)
        assertEquals("estres", s.nodo.id)
    }
    @Test fun llega_a_proximo_paso() {
        val vm = crearVm(true)
        vm.elegir(Opcion("Respiración guiada", "paso_respirar"))
        assertEquals(AccionPaso.RESPIRAR, vm.state.value.nodo.proximoPaso?.accion)
    }
    @Test fun nodo_desconocido_vuelve_al_inicio() {
        assertEquals(ChatArbol.INICIO, ChatArbol.nodo("no_existe").id)
    }
    @Test fun texto_con_senal_critica_activa_crisis() {
        val vm = crearVm(true)
        vm.enviarTexto("no quiero seguir viviendo")
        assertTrue(vm.state.value.crisis)
        vm.consumirCrisis()
        assertFalse(vm.state.value.crisis)
    }
    @Test fun texto_normal_recibe_respuesta_y_vuelve_al_inicio() {
        val vm = crearVm(true)
        vm.enviarTexto("hoy estoy cansado")
        val s = vm.state.value
        assertEquals(3, s.mensajes.size)
        assertEquals(ChatArbol.INICIO, s.nodo.id)
    }
    @Test fun texto_vacio_se_ignora_y_reiniciar_limpia() {
        val vm = crearVm(true)
        vm.enviarTexto("   ")
        assertEquals(1, vm.state.value.mensajes.size)
        vm.elegir(Opcion("Siento estrés", "estres"))
        vm.reiniciar()
        assertEquals(1, vm.state.value.mensajes.size)
    }
}
