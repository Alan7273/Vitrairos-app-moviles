package com.vitairos.vitairosm.ui.screens.appointments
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
class AppointmentsViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val citaRepo = mockk<CitaRepository>()
    private val cita = TestData.cita(id = 1)

    private fun crearVm(): AppointmentsViewModel {
        val profRepo = mockk<ProfesionalRepository>()
        val session = mockk<SessionManager>()
        every { session.userId } returns flowOf(1L)
        every { citaRepo.deUsuario(1L) } returns flowOf(listOf(cita))
        every { profRepo.observarTodos() } returns flowOf(listOf(TestData.profesional(2, "Dra. Test")))
        coEvery { citaRepo.cancelar(any()) } just Runs
        coEvery { citaRepo.reprogramar(any(), any()) } just Runs
        return AppointmentsViewModel(citaRepo, profRepo, session)
    }

    @Test fun lista_citas_con_nombre_del_profesional() = runTest {
        val vm = crearVm()
        assertEquals("Dra. Test", vm.citas.first { it.isNotEmpty() }[0].profesional)
        assertEquals(21, vm.bloques.size)
    }
    @Test fun cancelar() {
        crearVm().cancelar(cita)
        coVerify { citaRepo.cancelar(cita) }
    }
    @Test fun reprogramar() {
        crearVm().reprogramar(cita, 123L)
        coVerify { citaRepo.reprogramar(cita, 123L) }
    }
}
