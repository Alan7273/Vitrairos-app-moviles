package com.vitairos.vitairosm.ui.screens.home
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
import com.vitairos.vitairosm.data.remote.ClimaActual
import com.vitairos.vitairosm.data.remote.ClimaApi
import com.vitairos.vitairosm.data.remote.ClimaResponse

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val usuarioRepo = mockk<UsuarioRepository>()
    private val checkInRepo = mockk<CheckInRepository>()
    private val citaRepo = mockk<CitaRepository>()
    private val climaApi = mockk<ClimaApi>()
    private val session = mockk<SessionManager>()

    private fun crearVm(
        historial: List<CheckInEntity> = emptyList(),
        citas: List<CitaEntity> = emptyList()
    ): HomeViewModel {
        every { session.userId } returns flowOf(1L)
        every { usuarioRepo.observar(1L) } returns flowOf(TestData.usuario())
        every { checkInRepo.historial(1L) } returns flowOf(historial)
        every { citaRepo.deUsuario(1L) } returns flowOf(citas)
        return HomeViewModel(usuarioRepo, checkInRepo, citaRepo, ClimaRepository(climaApi), session)
    }

    @Test fun estado_con_checkin_de_hoy_pendientes_y_proxima_cita() = runTest {
        val cita = TestData.cita(id = 1, sincronizado = true)
        val vm = crearVm(listOf(TestData.checkIn(sincronizado = false)), listOf(cita))
        val s = vm.state.first { it.alias.isNotEmpty() }
        assertEquals("Ana", s.alias)
        assertTrue(s.checkInHoy)
        assertTrue(s.racha >= 1)
        assertEquals(1, s.pendientes)
        assertEquals(cita, s.proximaCita)
    }
    @Test fun sin_registros_ni_citas() = runTest {
        val s = crearVm().state.first { it.alias.isNotEmpty() }
        assertFalse(s.checkInHoy)
        assertEquals(0, s.racha)
        assertEquals(0, s.pendientes)
        assertNull(s.proximaCita)
    }
    @Test fun cita_cancelada_no_es_proxima() = runTest {
        val vm = crearVm(citas = listOf(TestData.cita(estado = Constantes.ESTADO_CANCELADA)))
        assertNull(vm.state.first { it.alias.isNotEmpty() }.proximaCita)
    }
    @Test fun sincronizar_ok() = runTest {
        coEvery { checkInRepo.sincronizar(1L) } returns true
        coEvery { citaRepo.sincronizar(1L) } returns true
        val vm = crearVm()
        vm.sincronizar()
        coVerify { checkInRepo.sincronizar(1L) }
        coVerify { citaRepo.sincronizar(1L) }
        val s = vm.state.first { it.alias.isNotEmpty() }
        assertFalse(s.sinConexion)
        assertFalse(s.sincronizando)
    }
    @Test fun sincronizar_sin_conexion() = runTest {
        coEvery { checkInRepo.sincronizar(1L) } returns false
        coEvery { citaRepo.sincronizar(1L) } returns true
        val vm = crearVm()
        vm.sincronizar()
        assertTrue(vm.state.first { it.alias.isNotEmpty() }.sinConexion)
    }
    @Test fun clima_ok() = runTest {
        coEvery { climaApi.actual(any(), any(), any()) } returns ClimaResponse(ClimaActual(20.4, 0, 1))
        val vm = crearVm()
        vm.cargarClima()
        val s = vm.state.first { it.alias.isNotEmpty() }
        assertEquals(20, s.clima?.temperatura)
        assertFalse(s.climaError)
    }
    @Test fun clima_con_error_no_rompe_el_home() = runTest {
        coEvery { climaApi.actual(any(), any(), any()) } throws RuntimeException("sin red")
        val vm = crearVm()
        vm.cargarClima()
        val s = vm.state.first { it.alias.isNotEmpty() }
        assertTrue(s.climaError)
        assertNull(s.clima)
    }
}
