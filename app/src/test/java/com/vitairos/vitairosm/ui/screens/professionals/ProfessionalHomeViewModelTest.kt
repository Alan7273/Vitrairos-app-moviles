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
class ProfessionalHomeViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val citaRepo = mockk<CitaRepository>()
    private val cita = TestData.cita(id = 1, usuarioId = 1, profesionalId = 2)

    private fun crearVm(): ProfessionalHomeViewModel {
        val profRepo = mockk<ProfesionalRepository>()
        val usuarioRepo = mockk<UsuarioRepository>()
        every { citaRepo.todas() } returns flowOf(listOf(cita))
        every { usuarioRepo.todos() } returns flowOf(listOf(TestData.usuario()))
        every { profRepo.observarTodos() } returns flowOf(listOf(TestData.profesional(2, "Dra. Test")))
        coEvery { citaRepo.cambiarEstado(any(), any()) } just Runs
        return ProfessionalHomeViewModel(citaRepo, profRepo, usuarioRepo)
    }

    @Test fun combina_cita_con_nombres() = runTest {
        val item = crearVm().citas.first { it.isNotEmpty() }[0]
        assertEquals("Ana", item.persona)
        assertEquals("Dra. Test", item.profesional)
    }
    @Test fun confirmar_y_marcar_realizada() {
        val vm = crearVm()
        vm.confirmar(cita)
        vm.realizada(cita)
        coVerify { citaRepo.cambiarEstado(cita, Constantes.ESTADO_CONFIRMADA) }
        coVerify { citaRepo.cambiarEstado(cita, Constantes.ESTADO_REALIZADA) }
    }
}
