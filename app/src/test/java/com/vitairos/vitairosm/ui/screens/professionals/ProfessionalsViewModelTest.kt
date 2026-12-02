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
class ProfessionalsViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private fun crearVm(): ProfessionalsViewModel {
        val repo = mockk<ProfesionalRepository>()
        every { repo.observarTodos() } returns flowOf(
            listOf(
                TestData.profesional(1, "Dra. Rojas", "Estrés, Sueño"),
                TestData.profesional(2, "Ps. Fuentes", "Relaciones, Familia")
            )
        )
        return ProfessionalsViewModel(repo)
    }

    @Test fun sin_filtros_muestra_todos() = runTest {
        assertEquals(2, crearVm().state.first { it.lista.isNotEmpty() }.lista.size)
    }
    @Test fun filtra_por_texto() = runTest {
        val vm = crearVm()
        vm.setQuery("fuentes")
        val s = vm.state.first { it.query == "fuentes" }
        assertEquals(listOf("Ps. Fuentes"), s.lista.map { it.nombre })
    }
    @Test fun filtra_por_area_y_la_quita_al_repetir() = runTest {
        val vm = crearVm()
        vm.setArea("Sueño")
        assertEquals(1, vm.state.first { it.area == "Sueño" }.lista.size)
        vm.setArea("Sueño")
        assertEquals(2, vm.state.first { it.area == null && it.lista.size == 2 }.lista.size)
    }
}
