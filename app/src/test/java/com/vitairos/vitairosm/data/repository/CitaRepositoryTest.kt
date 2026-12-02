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
import com.vitairos.vitairosm.data.local.dao.CitaDao
import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.data.remote.CitaApi
import com.vitairos.vitairosm.data.remote.CitaDto
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CitaRepositoryTest {
    private val dao = mockk<CitaDao>()
    private val api = mockk<CitaApi>()
    private val usuarioDao = mockk<UsuarioDao>()
    private val repo = CitaRepository(dao, api, usuarioDao, CoroutineScope(UnconfinedTestDispatcher()))

    private fun respuesta(id: Long) = CitaDto(
        id = id, usuarioEmail = "ana@mail.cl", profesionalId = 2, fechaHora = 1L,
        motivo = "m", estado = Constantes.ESTADO_SOLICITADA
    )

    private fun stubEnvio(local: CitaEntity) {
        coEvery { dao.buscarPorId(local.id) } returns local
        coEvery { usuarioDao.buscarPorId(1L) } returns TestData.usuario()
        coEvery { dao.actualizar(any()) } just Runs
        coEvery { api.crear(any()) } returns respuesta(90)
        coEvery { api.actualizar(any(), any()) } returns respuesta(90)
    }

    @Test fun agendar_guarda_como_solicitada_y_sincroniza() = runTest {
        val local = TestData.cita(id = 5)
        coEvery { dao.insertar(any()) } returns 5L
        stubEnvio(local)
        assertEquals(5L, repo.agendar(local))
        coVerify { dao.insertar(match { it.estado == Constantes.ESTADO_SOLICITADA && !it.sincronizado }) }
        coVerify { dao.actualizar(match { it.remoteId == 90L && it.sincronizado }) }
    }
    @Test fun agendar_sin_red_queda_pendiente() = runTest {
        val local = TestData.cita(id = 5)
        coEvery { dao.insertar(any()) } returns 5L
        stubEnvio(local)
        coEvery { api.crear(any()) } throws IOException("sin red")
        repo.agendar(local)
        coVerify(exactly = 0) { dao.actualizar(match { it.sincronizado }) }
    }
    @Test fun cancelar_cambia_estado_y_marca_pendiente() = runTest {
        val local = TestData.cita(id = 4)
        stubEnvio(local)
        repo.cancelar(local)
        coVerify { dao.actualizar(match { it.estado == Constantes.ESTADO_CANCELADA && !it.sincronizado }) }
    }
    @Test fun reprogramar_cambia_fecha_y_estado() = runTest {
        val local = TestData.cita(id = 4)
        stubEnvio(local)
        repo.reprogramar(local, 999L)
        coVerify { dao.actualizar(match { it.fechaHora == 999L && it.estado == Constantes.ESTADO_REPROGRAMADA }) }
    }
    @Test fun cambiarEstado_actualiza() = runTest {
        val local = TestData.cita(id = 4)
        stubEnvio(local)
        repo.cambiarEstado(local, Constantes.ESTADO_CONFIRMADA)
        coVerify { dao.actualizar(match { it.estado == Constantes.ESTADO_CONFIRMADA }) }
    }
    @Test fun sincronizar_descarga_citas_nuevas() = runTest {
        coEvery { dao.pendientes(1L) } returns emptyList()
        coEvery { usuarioDao.buscarPorId(1L) } returns TestData.usuario()
        coEvery { dao.listaDeUsuario(1L) } returns emptyList()
        coEvery { api.listar("ana@mail.cl") } returns listOf(respuesta(31))
        coEvery { dao.insertar(any()) } returns 1L
        assertTrue(repo.sincronizar(1L))
        coVerify { dao.insertar(match { it.remoteId == 31L && it.sincronizado }) }
    }
    @Test fun sincronizar_sin_conexion_devuelve_false() = runTest {
        coEvery { dao.pendientes(1L) } returns emptyList()
        coEvery { usuarioDao.buscarPorId(1L) } returns TestData.usuario()
        coEvery { dao.listaDeUsuario(1L) } returns emptyList()
        coEvery { api.listar(any()) } throws IOException("sin red")
        assertFalse(repo.sincronizar(1L))
    }
}
