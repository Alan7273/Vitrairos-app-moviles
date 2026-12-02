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
import com.vitairos.vitairosm.data.local.dao.CheckInDao
import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.data.remote.CheckInApi
import com.vitairos.vitairosm.data.remote.CheckInDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInRepositoryTest {
    private val dao = mockk<CheckInDao>()
    private val api = mockk<CheckInApi>()
    private val usuarioDao = mockk<UsuarioDao>()
    private val repo = CheckInRepository(dao, api, usuarioDao, CoroutineScope(UnconfinedTestDispatcher()))

    private fun respuesta(id: Long) = CheckInDto(id = id, usuarioEmail = "ana@mail.cl", animo = 3, fecha = 1L)

    private fun stubEnvio(local: CheckInEntity) {
        coEvery { dao.buscarPorId(local.id) } returns local
        coEvery { usuarioDao.buscarPorId(1L) } returns TestData.usuario()
        coEvery { dao.actualizar(any()) } just Runs
    }

    @Test fun guardar_rechaza_animo_invalido() = runTest {
        try {
            repo.guardar(TestData.checkIn(animo = 9))
            fail("Debía lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("entre 1 y 5"))
        }
    }
    @Test fun guardar_envia_y_marca_sincronizado() = runTest {
        val local = TestData.checkIn(id = 10)
        coEvery { dao.insertar(any()) } returns 10L
        stubEnvio(local)
        coEvery { api.crear(any()) } returns respuesta(77)
        assertEquals(10L, repo.guardar(local))
        coVerify { dao.actualizar(match { it.remoteId == 77L && it.sincronizado }) }
    }
    @Test fun guardar_sin_red_queda_pendiente() = runTest {
        val local = TestData.checkIn(id = 10)
        coEvery { dao.insertar(any()) } returns 10L
        stubEnvio(local)
        coEvery { api.crear(any()) } throws IOException("sin red")
        repo.guardar(local)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }
    @Test fun editar_actualiza_en_el_servidor() = runTest {
        val local = TestData.checkIn(id = 3, remoteId = 50)
        stubEnvio(local)
        coEvery { api.actualizar(50L, any()) } returns respuesta(50)
        repo.editar(local)
        coVerify { dao.actualizar(match { it.actualizadoEn != null && !it.sincronizado }) }
        coVerify { api.actualizar(50L, any()) }
    }
    @Test fun editar_con_404_recrea_el_registro() = runTest {
        val local = TestData.checkIn(id = 3, remoteId = 50)
        stubEnvio(local)
        val http404 = HttpException(Response.error<Any>(404, "".toResponseBody("text/plain".toMediaType())))
        coEvery { api.actualizar(50L, any()) } throws http404
        coEvery { api.crear(any()) } returns respuesta(99)
        repo.editar(local)
        coVerify { api.crear(any()) }
        coVerify { dao.actualizar(match { it.remoteId == 99L && it.sincronizado }) }
    }
    @Test fun eliminar_borra_local_y_remoto() = runTest {
        coEvery { dao.eliminar(any()) } just Runs
        coEvery { api.eliminar(50L) } just Runs
        repo.eliminar(TestData.checkIn(remoteId = 50))
        coVerify { dao.eliminar(any()) }
        coVerify { api.eliminar(50L) }
    }
    @Test fun eliminar_sin_remoteId_no_llama_al_servidor() = runTest {
        coEvery { dao.eliminar(any()) } just Runs
        repo.eliminar(TestData.checkIn(remoteId = null))
        coVerify(exactly = 0) { api.eliminar(any()) }
    }
    @Test fun sincronizar_envia_pendientes_y_descarga_nuevos() = runTest {
        val local = TestData.checkIn(id = 1)
        coEvery { dao.pendientes(1L) } returns listOf(local)
        stubEnvio(local)
        coEvery { api.crear(any()) } returns respuesta(60)
        coEvery { dao.listaDeUsuario(1L) } returns listOf(local.copy(remoteId = 60))
        coEvery { api.listar("ana@mail.cl") } returns listOf(respuesta(60), respuesta(61))
        coEvery { dao.insertar(any()) } returns 2L
        assertTrue(repo.sincronizar(1L))
        coVerify(exactly = 1) { dao.insertar(any()) }
        coVerify { dao.insertar(match { it.remoteId == 61L && it.sincronizado }) }
    }
    @Test fun sincronizar_sin_conexion_devuelve_false() = runTest {
        coEvery { dao.pendientes(1L) } returns emptyList()
        coEvery { usuarioDao.buscarPorId(1L) } returns TestData.usuario()
        coEvery { dao.listaDeUsuario(1L) } returns emptyList()
        coEvery { api.listar(any()) } throws IOException("sin red")
        assertFalse(repo.sincronizar(1L))
    }
}
