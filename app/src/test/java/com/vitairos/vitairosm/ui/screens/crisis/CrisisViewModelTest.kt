package com.vitairos.vitairosm.ui.screens.crisis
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
class CrisisViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    @Test fun expone_el_contacto_de_confianza() = runTest {
        val repo = mockk<UsuarioRepository>()
        val session = mockk<SessionManager>()
        every { session.userId } returns flowOf(1L)
        every { repo.observar(1L) } returns flowOf(TestData.usuario())
        val c = CrisisViewModel(repo, session).contacto.first { it != null }
        assertEquals("Mamá", c!!.nombre)
        assertEquals("+56912345678", c.telefono)
    }
}
