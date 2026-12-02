package com.vitairos.vitairosm.ui.screens.auth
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
class PinViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val usuarioRepo = mockk<UsuarioRepository>()
    private val session = mockk<SessionManager>()

    private fun crearVm(): PinViewModel {
        every { session.userId } returns flowOf(1L)
        every { usuarioRepo.observar(1L) } returns flowOf(TestData.usuario(pin = "1234", pinActivo = true))
        return PinViewModel(usuarioRepo, session)
    }

    @Test fun pin_correcto_entrega_rol() {
        val vm = crearVm()
        var rol: String? = null
        vm.verificar("1234") { rol = it }
        assertEquals(Constantes.ROL_USUARIO, rol)
        assertNull(vm.error.value)
    }
    @Test fun pin_incorrecto_muestra_error() {
        val vm = crearVm()
        var llamado = false
        vm.verificar("0000") { llamado = true }
        assertFalse(llamado)
        assertEquals("PIN incorrecto", vm.error.value)
    }
    @Test fun cerrar_sesion() {
        coEvery { session.cerrarSesion() } just Runs
        val vm = crearVm()
        var listo = false
        vm.cerrarSesion { listo = true }
        coVerify { session.cerrarSesion() }
        assertTrue(listo)
    }
}
