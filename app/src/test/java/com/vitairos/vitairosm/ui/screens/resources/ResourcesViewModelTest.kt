package com.vitairos.vitairosm.ui.screens.resources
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
class ResourcesViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<RecursoRepository>()
    private val lista = listOf(
        TestData.recurso(1, "Dormir mejor", "Sueño y descanso"),
        TestData.recurso(2, "Respirar un minuto", "Respiración y relajación", favorito = true),
        TestData.recurso(3, "Ordenar tareas", "Organización ante sobrecarga")
    )

    private fun crearVm(): ResourcesViewModel {
        every { repo.observarTodos() } returns flowOf(lista)
        coEvery { repo.marcarFavorito(any(), any()) } just Runs
        return ResourcesViewModel(repo)
    }

    @Test fun lista_todo_y_categorias() = runTest {
        val s = crearVm().state.first { it.lista.isNotEmpty() }
        assertEquals(3, s.lista.size)
        assertEquals(3, s.categorias.size)
    }
    @Test fun busca_por_texto() = runTest {
        val vm = crearVm()
        vm.setQuery("dormir")
        assertEquals(1, vm.state.first { it.query == "dormir" }.lista.size)
    }
    @Test fun filtra_por_categoria_y_la_quita_al_repetir() = runTest {
        val vm = crearVm()
        vm.setCategoria("Sueño y descanso")
        assertEquals(1, vm.state.first { it.categoria == "Sueño y descanso" }.lista.size)
        vm.setCategoria("Sueño y descanso")
        assertEquals(3, vm.state.first { it.categoria == null && it.lista.size == 3 }.lista.size)
    }
    @Test fun solo_favoritos() = runTest {
        val vm = crearVm()
        vm.toggleSoloFav()
        val s = vm.state.first { it.soloFav }
        assertEquals(listOf("Respirar un minuto"), s.lista.map { it.titulo })
    }
    @Test fun marcar_favorito_invierte_el_valor() {
        crearVm().toggleFavorito(lista[0])
        coVerify { repo.marcarFavorito(1L, true) }
    }
}
