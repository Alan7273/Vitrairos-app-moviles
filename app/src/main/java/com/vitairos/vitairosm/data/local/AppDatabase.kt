package com.vitairos.vitairosm.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.vitairos.vitairosm.data.local.dao.CheckInDao
import com.vitairos.vitairosm.data.local.dao.CitaDao
import com.vitairos.vitairosm.data.local.dao.ProfesionalDao
import com.vitairos.vitairosm.data.local.dao.RecursoDao
import com.vitairos.vitairosm.data.local.dao.UsuarioDao
import com.vitairos.vitairosm.data.local.entity.CheckInEntity
import com.vitairos.vitairosm.data.local.entity.CitaEntity
import com.vitairos.vitairosm.data.local.entity.ProfesionalEntity
import com.vitairos.vitairosm.data.local.entity.RecursoEntity
import com.vitairos.vitairosm.data.local.entity.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        CheckInEntity::class,
        ProfesionalEntity::class,
        CitaEntity::class,
        RecursoEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun checkInDao(): CheckInDao
    abstract fun profesionalDao(): ProfesionalDao
    abstract fun citaDao(): CitaDao
    abstract fun recursoDao(): RecursoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vitairos.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
    }
}