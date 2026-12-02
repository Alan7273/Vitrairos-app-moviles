package com.vitairos.vitairosm.ui.screens.profile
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
class ProfileViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val usuarioRepo = mockk<UsuarioRepository>()
    private val session = mockk<SessionManager>()

    private fun TestScope.crearVm(): ProfileViewModel {
        every { session.userId } returns flowOf(1L)
        every { usuarioRepo.observar(1L) } returns flowOf(TestData.usuario())
        coEvery { usuarioRepo.actualizar(any()) } just Runs
        val vm = ProfileViewModel(usuarioRepo, session)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.usuario.collect {} }
        return vm
    }

    @Test fun guarda_perfil() = runTest {
        crearVm().guardarPerfil(" Ana María ", " dormir mejor ", "🌿")
        coVerify {
            usuarioRepo.actualizar(match { it.alias == "Ana María" && it.objetivo == "dormir mejor" && it.avatar == "🌿" })
        }
    }
    @Test fun recordatorio_y_hora() = runTest {
        val vm = crearVm()
        vm.setRecordatorio(false)
        coVerify { usuarioRepo.actualizar(match { !it.recordatorioActivo }) }
        assertTrue(vm.setHora("07:30"))
        coVerify { usuarioRepo.actualizar(match { it.horaRecordatorio == "07:30" }) }
    }
    @Test fun hora_invalida_se_rechaza() = runTest {
        val vm = crearVm()
        assertFalse(vm.setHora("25:00"))
        coVerify(exactly = 0) { usuarioRepo.actualizar(any()) }
    }
    @Test fun pin_valido_se_activa_y_se_desactiva() = runTest {
        val vm = crearVm()
        assertTrue(vm.activarPin("1234"))
        coVerify { usuarioRepo.actualizar(match { it.pinActivo && it.pin == "1234" }) }
        vm.desactivarPin()
        coVerify { usuarioRepo.actualizar(match { !it.pinActivo && it.pin == "" }) }
    }
    @Test fun pin_invalido_se_rechaza() = runTest {
        val vm = crearVm()
        assertFalse(vm.activarPin("12"))
        assertFalse(vm.activarPin("abcd"))
        coVerify(exactly = 0) { usuarioRepo.actualizar(any()) }
    }
    @Test fun cerrar_sesion() = runTest {
        coEvery { session.cerrarSesion() } just Runs
        var listo = false
        crearVm().cerrarSesion { listo = true }
        coVerify { session.cerrarSesion() }
        assertTrue(listo)
    }
}
