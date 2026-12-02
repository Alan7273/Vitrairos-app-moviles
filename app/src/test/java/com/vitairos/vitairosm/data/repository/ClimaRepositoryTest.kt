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
import com.vitairos.vitairosm.data.remote.ClimaActual
import com.vitairos.vitairosm.data.remote.ClimaApi
import com.vitairos.vitairosm.data.remote.ClimaResponse

class ClimaRepositoryTest {
    private val api = mockk<ClimaApi>()
    private val repo = ClimaRepository(api)

    @Test fun traducir_despejado_sugiere_salir() {
        val c = ClimaRepository.traducir(18.6, 0)
        assertEquals(19, c.temperatura)
        assertEquals("Despejado", c.descripcion)
        assertTrue(c.sugerencia.contains("aire"))
    }
    @Test fun traducir_lluvia_sugiere_techo() {
        val c = ClimaRepository.traducir(10.0, 61)
        assertEquals("Con lluvia", c.descripcion)
        assertTrue(c.sugerencia.contains("bajo techo"))
    }
    @Test fun traducir_codigos_varios() {
        assertEquals("Parcialmente nublado", ClimaRepository.traducir(10.0, 2).descripcion)
        assertEquals("Con niebla", ClimaRepository.traducir(10.0, 45).descripcion)
        assertEquals("Con nieve", ClimaRepository.traducir(0.0, 73).descripcion)
        assertEquals("Tormenta", ClimaRepository.traducir(10.0, 95).descripcion)
        assertEquals("Variable", ClimaRepository.traducir(10.0, 999).descripcion)
    }
    @Test fun obtener_ok() = runTest {
        coEvery { api.actual(any(), any(), any()) } returns ClimaResponse(ClimaActual(20.4, 0, 1))
        val r = repo.obtener()
        assertTrue(r.isSuccess)
        assertEquals(20, r.getOrNull()!!.temperatura)
    }
    @Test fun obtener_sin_datos_falla() = runTest {
        coEvery { api.actual(any(), any(), any()) } returns ClimaResponse(null)
        assertTrue(repo.obtener().isFailure)
    }
    @Test fun obtener_sin_red_falla() = runTest {
        coEvery { api.actual(any(), any(), any()) } throws java.io.IOException("sin red")
        assertTrue(repo.obtener().isFailure)
    }
}
