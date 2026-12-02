package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.TestData
import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.util.Hash
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioRepositoryTest {
    private val dao = mockk<UsuarioDao>()
    private val repo = UsuarioRepository(dao)

    // Usuario tal como queda guardado en la BD: password con hash + sal
    private fun usuarioGuardado(password: String = "123456"): com.vitairos.vitairosm.data.local.entity.UsuarioEntity {
        val sal = Hash.nuevaSal()
        return TestData.usuario().copy(sal = sal, password = Hash.sha256(password, sal))
    }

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
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns usuarioGuardado()
        assertNotNull(repo.login(" ANA@mail.cl", "123456"))
    }

    @Test fun login_con_password_incorrecta_devuelve_null() = runTest {
        coEvery { dao.buscarPorEmail("ana@mail.cl") } returns usuarioGuardado()
        assertNull(repo.login("ana@mail.cl", "mala"))
    }

    @Test fun login_con_correo_inexistente_devuelve_null() = runTest {
        coEvery { dao.buscarPorEmail(any()) } returns null
        assertNull(repo.login("x@mail.cl", "mala"))
    }
}
