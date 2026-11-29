package com.vitairos.vitairosm.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "vitairos_session")

class SessionManager(private val context: Context) {
    private val keyUser = longPreferencesKey("user_id")
    private val keyOnboarding = booleanPreferencesKey("onboarding_done")
    private val keyChat = booleanPreferencesKey("chat_limites_vistos")

    val userId: Flow<Long?> = context.dataStore.data.map { it[keyUser] }
    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { it[keyOnboarding] ?: false }
    val chatLimitesVistos: Flow<Boolean> = context.dataStore.data.map { it[keyChat] ?: false }

    suspend fun iniciarSesion(id: Long) { context.dataStore.edit { it[keyUser] = id } }
    suspend fun cerrarSesion() { context.dataStore.edit { it.remove(keyUser) } }
    suspend fun marcarOnboarding() { context.dataStore.edit { it[keyOnboarding] = true } }
    suspend fun marcarChatLimites() { context.dataStore.edit { it[keyChat] = true } }
}