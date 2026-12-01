package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.CitaDao
import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.data.local.entity.CitaEntity
import com.vitairos.vitairosm.data.remote.CitaApi
import com.vitairos.vitairosm.data.remote.aDto
import com.vitairos.vitairosm.data.remote.aEntity
import com.vitairos.vitairosm.util.Constantes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class CitaRepository(
    private val dao: CitaDao,
    private val api: CitaApi,
    private val usuarioDao: UsuarioDao,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val mutex = Mutex()

    fun deUsuario(usuarioId: Long): Flow<List<CitaEntity>> = dao.observarDeUsuario(usuarioId)
    fun todas(): Flow<List<CitaEntity>> = dao.observarTodas()

    suspend fun agendar(cita: CitaEntity): Long {
        val id = dao.insertar(cita.copy(estado = Constantes.ESTADO_SOLICITADA, sincronizado = false))
        scope.launch { enviar(id) }
        return id
    }

    suspend fun cancelar(cita: CitaEntity) = cambiar(cita.copy(estado = Constantes.ESTADO_CANCELADA))

    suspend fun reprogramar(cita: CitaEntity, nuevaFecha: Long) =
        cambiar(cita.copy(fechaHora = nuevaFecha, estado = Constantes.ESTADO_REPROGRAMADA))

    suspend fun cambiarEstado(cita: CitaEntity, estado: String) = cambiar(cita.copy(estado = estado))

    suspend fun sincronizar(usuarioId: Long): Boolean {
        var ok = true
        dao.pendientes(usuarioId).forEach { if (!enviar(it.id)) ok = false }
        return descargar(usuarioId) && ok
    }

    private suspend fun cambiar(cita: CitaEntity) {
        dao.actualizar(cita.copy(sincronizado = false))
        scope.launch { enviar(cita.id) }
    }

    private suspend fun enviar(id: Long): Boolean = mutex.withLock {
        val local = dao.buscarPorId(id) ?: return@withLock false
        if (local.sincronizado) return@withLock true
        val email = usuarioDao.buscarPorId(local.usuarioId)?.email ?: return@withLock false
        runCatching {
            val dto = local.aDto(email)
            val remotoId = local.remoteId
            val respuesta = if (remotoId == null) {
                api.crear(dto)
            } else {
                try {
                    api.actualizar(remotoId, dto)
                } catch (e: HttpException) {
                    if (e.code() == 404) api.crear(dto.copy(id = null)) else throw e
                }
            }
            dao.actualizar(local.copy(remoteId = respuesta.id, sincronizado = true))
        }.isSuccess
    }

    private suspend fun descargar(usuarioId: Long): Boolean {
        val email = usuarioDao.buscarPorId(usuarioId)?.email ?: return false
        return runCatching {
            val conocidos = dao.listaDeUsuario(usuarioId).mapNotNull { it.remoteId }.toSet()
            api.listar(email)
                .filter { it.id != null && it.id !in conocidos }
                .forEach { dao.insertar(it.aEntity(usuarioId)) }
        }.isSuccess
    }
}