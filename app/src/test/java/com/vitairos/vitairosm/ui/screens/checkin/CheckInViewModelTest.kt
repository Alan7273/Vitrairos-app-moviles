package com.vitairos.vitairosm.ui.screens.checkin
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
class CheckInViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<CheckInRepository>()
    private val session = mockk<SessionManager>()
    private lateinit var vm: CheckInViewModel

    @org.junit.Before fun preparar() {
        every { session.userId } returns flowOf(1L)
        coEvery { repo.guardar(any()) } returns 1L
        coEvery { repo.editar(any()) } just Runs
        vm = CheckInViewModel(repo, session)
    }

    @Test fun guardar_sin_animo_muestra_error() {
        vm.guardar()
        assertEquals("Elige cómo te sientes para guardar", vm.state.value.error)
        assertFalse(vm.state.value.guardado)
        coVerify(exactly = 0) { repo.guardar(any()) }
    }
    @Test fun guardar_nuevo_con_campos_opcionales() {
        vm.setAnimo(4)
        vm.setCategoria("Trabajo")
        vm.toggleEtiqueta("Calma")
        vm.toggleEtiqueta("Gratitud")
        vm.setEnergia(3)
        vm.setNota("  buen día ")
        vm.guardar()
        coVerify {
            repo.guardar(match {
                it.animo == 4 && it.categoria == "Trabajo" && it.etiquetas == "Calma,Gratitud" &&
                    it.energia == 3 && it.nota == "buen día"
            })
        }
        assertTrue(vm.state.value.guardado)
        assertFalse(vm.state.value.crisis)
    }
    @Test fun nota_con_senal_critica_activa_crisis() {
        vm.setAnimo(1)
        vm.setNota("quiero morir")
        vm.guardar()
        assertTrue(vm.state.value.crisis)
        vm.consumirCrisis()
        assertFalse(vm.state.value.crisis)
    }
    @Test fun categoria_y_energia_se_deseleccionan_al_repetir() {
        vm.setCategoria("Familia"); vm.setCategoria("Familia")
        assertNull(vm.state.value.categoria)
        vm.setEnergia(2); vm.setEnergia(2)
        assertNull(vm.state.value.energia)
        vm.toggleEtiqueta("Calma"); vm.toggleEtiqueta("Calma")
        assertTrue(vm.state.value.etiquetas.isEmpty())
    }
    @Test fun editar_carga_el_registro_y_guarda_cambios() {
        coEvery { repo.obtener(9L) } returns TestData.checkIn(id = 9, animo = 3, etiquetas = "Calma,Gratitud")
        vm.iniciar(9L)
        assertEquals(3, vm.state.value.animo)
        assertEquals(setOf("Calma", "Gratitud"), vm.state.value.etiquetas)
        assertEquals(9L, vm.state.value.editandoId)
        vm.setAnimo(2)
        vm.guardar()
        coVerify { repo.editar(match { it.id == 9L && it.animo == 2 }) }
        assertTrue(vm.state.value.guardado)
    }
    @Test fun iniciar_dos_veces_no_recarga() {
        coEvery { repo.obtener(any()) } returns TestData.checkIn(id = 9)
        vm.iniciar(9L)
        vm.iniciar(9L)
        coVerify(exactly = 1) { repo.obtener(9L) }
    }
    @Test fun eliminar_borra_y_continua() {
        val original = TestData.checkIn(id = 9)
        coEvery { repo.obtener(9L) } returns original
        coEvery { repo.eliminar(any()) } just Runs
        vm.iniciar(9L)
        var listo = false
        vm.eliminar { listo = true }
        coVerify { repo.eliminar(original) }
        assertTrue(listo)
    }
}
