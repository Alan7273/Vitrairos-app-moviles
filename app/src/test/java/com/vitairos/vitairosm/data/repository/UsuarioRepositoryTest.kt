package com.vitairos.vitairosm.data.repository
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
import com.vitairos.vitairosm.data.local.dao.UsuarioDao

class UsuarioRepositoryTest {
    private val dao = mockk<UsuarioDao>()
    private val repo = UsuarioRepository(dao)

    @Test fun registrar_normaliza_el_correo_y_guarda() = runTest {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns null
        coEvery { dao.insertar(any()) } returns 5L
        val r = repo.registrar(TestData.usuario().copy(email = "  ANA@mail.cl "))
        assertEquals(5L, r.getOrNull())
        coVerify { dao.insertar(match { it.email == "ana@mail.cl" }) }
    }
    @Test fun registrar_correo_repetido_falla() = runTest {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns TestData.usuario()
        val r = repo.registrar(TestData.usuario())
        assertTrue(r.isFailure)
        assertEquals("Ese correo ya está registrado", r.exceptionOrNull()!!.message)
    }
    @Test fun login_normaliza_el_correo() = runTest {
        coEvery { dao.login("ana@mail.cl", "123456") } returns TestData.usuario()
        assertNotNull(repo.login(" ANA@mail.cl", "123456"))
    }
    @Test fun login_incorrecto_devuelve_null() = runTest {
        coEvery { dao.login(any(), any()) } returns null
        assertNull(repo.login("x@mail.cl", "mala"))
    }
}
