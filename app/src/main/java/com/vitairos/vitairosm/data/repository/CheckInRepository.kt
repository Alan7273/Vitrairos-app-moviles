package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.CheckInDao
import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.data.local.entity.CheckInEntity
import com.vitairos.vitairosm.data.remote.CheckInApi
import com.vitairos.vitairosm.data.remote.aDto
import com.vitairos.vitairosm.data.remote.aEntity
import com.vitairos.vitairosm.util.FechaUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class CheckInRepository(
    private val dao: CheckInDao,
    private val api: CheckInApi,
    private val usuarioDao: UsuarioDao,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val mutex = Mutex()

    fun historial(usuarioId: Long): Flow<List<CheckInEntity>> = dao.observarHistorial(usuarioId)
    fun ultimos7Dias(usuarioId: Long): Flow<List<CheckInEntity>> =
        dao.observarDesde(usuarioId, FechaUtil.haceDias(6))

    suspend fun obtener(id: Long): CheckInEntity? = dao.buscarPorId(id)

    suspend fun guardar(checkIn: CheckInEntity): Long {
        require(checkIn.animo in 1..5) { "El ánimo debe estar entre 1 y 5" }
        val id = dao.insertar(checkIn.copy(sincronizado = false))
        scope.launch { enviar(id) }
        return id
    }

    suspend fun editar(checkIn: CheckInEntity) {
        dao.actualizar(checkIn.copy(actualizadoEn = System.currentTimeMillis(), sincronizado = false))
        scope.launch { enviar(checkIn.id) }
    }

    suspend fun eliminar(checkIn: CheckInEntity) {
        dao.actualizar(checkIn.copy(eliminado = true, sincronizado = false))
        scope.launch { borrarPendientes(checkIn.usuarioId) }
    }

    /** Envía los pendientes y descarga lo que falte. Devuelve true si todo salió bien. */
    suspend fun sincronizar(usuarioId: Long): Boolean {
        var ok = borrarPendientes(usuarioId)
        dao.pendientes(usuarioId).forEach { if (!enviar(it.id)) ok = false }
        return descargar(usuarioId) && ok
    }

    private suspend fun enviar(id: Long): Boolean = mutex.withLock {
        val local = dao.buscarPorId(id) ?: return@withLock false
        if (local.sincronizado) return@withLock true
        if (local.eliminado) return@withLock true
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

    private suspend fun borrarPendientes(usuarioId: Long): Boolean = mutex.withLock {
        var ok = true
        dao.pendientesEliminar(usuarioId).forEach { c ->
            val remoto = c.remoteId
            val borrado = if (remoto == null) {
                true // nunca llegó al servidor
            } else {
                try {
                    api.eliminar(remoto)
                    true
                } catch (e: HttpException) {
                    e.code() == 404 // ya no existe en el servidor
                } catch (e: Exception) {
                    false // sin conexión: se reintenta en la próxima sincronización
                }
            }
            if (borrado) dao.eliminar(c) else ok = false
        }
        ok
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