package com.vitairos.vitairosm.ui.screens.professionals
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
class BookingViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val profRepo = mockk<ProfesionalRepository>()
    private val citaRepo = mockk<CitaRepository>()
    private val checkInRepo = mockk<CheckInRepository>()
    private val usuarioRepo = mockk<UsuarioRepository>()
    private val session = mockk<SessionManager>()

    private fun crearVm(): BookingViewModel {
        every { session.userId } returns flowOf(1L)
        coEvery { profRepo.obtener(2L) } returns TestData.profesional(2)
        every { usuarioRepo.observar(1L) } returns flowOf(TestData.usuario())
        every { checkInRepo.ultimos7Dias(1L) } returns flowOf(listOf(TestData.checkIn()))
        coEvery { citaRepo.agendar(any()) } returns 1L
        return BookingViewModel(profRepo, citaRepo, checkInRepo, usuarioRepo, session)
    }

    @Test fun cargar_trae_profesional_y_21_bloques() {
        val vm = crearVm()
        vm.cargar(2L)
        assertEquals(2L, vm.state.value.profesional?.id)
        assertEquals(21, vm.state.value.slots.size)
    }
    @Test fun resumen_sin_bloque_da_error() {
        val vm = crearVm()
        vm.cargar(2L)
        vm.irAResumen()
        assertEquals("Elige un bloque horario", vm.state.value.error)
    }
    @Test fun resumen_sin_motivo_da_error() {
        val vm = crearVm()
        vm.cargar(2L)
        vm.elegirSlot(vm.state.value.slots[0])
        vm.irAResumen()
        assertEquals("Cuéntanos brevemente el motivo de la consulta", vm.state.value.error)
    }
    @Test fun flujo_completo_confirma_con_resumen_autorizado() {
        val vm = crearVm()
        vm.cargar(2L)
        vm.elegirSlot(vm.state.value.slots[0])
        vm.setMotivo("Estrés académico")
        vm.setCompartir(true)
        vm.irAResumen()
        assertTrue(vm.state.value.enResumen)
        assertTrue(vm.state.value.resumen.contains("Ana"))
        vm.confirmar()
        assertTrue(vm.state.value.confirmada)
        coVerify {
            citaRepo.agendar(match {
                it.profesionalId == 2L && it.compartirResumen && it.resumenContexto.isNotBlank() &&
                    it.motivo == "Estrés académico"
            })
        }
    }
    @Test fun sin_autorizar_no_guarda_resumen() {
        val vm = crearVm()
        vm.cargar(2L)
        vm.elegirSlot(vm.state.value.slots[0])
        vm.setMotivo("Sueño")
        vm.irAResumen()
        vm.confirmar()
        coVerify { citaRepo.agendar(match { !it.compartirResumen && it.resumenContexto.isEmpty() }) }
    }
    @Test fun volver_a_editar() {
        val vm = crearVm()
        vm.cargar(2L)
        vm.elegirSlot(vm.state.value.slots[0])
        vm.setMotivo("x")
        vm.irAResumen()
        vm.volverAEditar()
        assertFalse(vm.state.value.enResumen)
    }
}
