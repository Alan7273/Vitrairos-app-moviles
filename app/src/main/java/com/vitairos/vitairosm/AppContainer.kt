package com.vitairos.vitairosm

import android.content.Context
import com.vitairos.vitairosm.data.local.AppDatabase
import com.vitairos.vitairosm.data.local.DataSeeder
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.vitairos.vitairosm.data.remote.ApiClient

class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)

    val session = SessionManager(context.applicationContext)
    val usuarioRepo = UsuarioRepository(db.usuarioDao())
    val checkInRepo = CheckInRepository(db.checkInDao(), ApiClient.checkIns, db.usuarioDao())
    val profesionalRepo = ProfesionalRepository(db.profesionalDao())
    val citaRepo = CitaRepository(db.citaDao(), ApiClient.citas, db.usuarioDao())
    val recursoRepo = RecursoRepository(db.recursoDao())
    val climaRepo = ClimaRepository(ApiClient.clima)

    private val seeder = DataSeeder(db)
    val seedJob: Job = CoroutineScope(Dispatchers.IO).launch { seeder.sembrarSiVacio() }
}