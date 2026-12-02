package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.util.Hash
import com.vitairos.vitairosm.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

class UsuarioRepository(private val dao: UsuarioDao) {
    suspend fun registrar(usuario: UsuarioEntity): Result<Long> {
        val email = usuario.email.trim().lowercase()
        if (dao.buscarPorEmail(email) != null)
            return Result.failure(IllegalStateException("Ese correo ya está registrado"))
        val sal = Hash.nuevaSal()
        return Result.success(
            dao.insertar(usuario.copy(email = email, sal = sal, password = Hash.sha256(usuario.password, sal)))
        )
    }

    suspend fun login(email: String, password: String): UsuarioEntity? {
        val u = dao.buscarPorEmail(email.trim().lowercase()) ?: return null
        return if (Hash.coincide(password, u.sal, u.password)) u else null
    }

    fun observar(id: Long): Flow<UsuarioEntity?> = dao.observarPorId(id)
    fun todos(): Flow<List<UsuarioEntity>> = dao.observarTodos()
    suspend fun actualizar(usuario: UsuarioEntity) = dao.actualizar(usuario)
}