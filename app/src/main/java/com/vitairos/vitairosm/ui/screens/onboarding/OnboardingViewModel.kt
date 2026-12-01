package com.vitairos.vitairosm.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitairos.vitairosm.data.local.SessionManager
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.data.repository.*
import com.vitairos.vitairosm.util.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
class OnboardingViewModel(private val session: SessionManager) : ViewModel() {
    fun aceptar(onListo: () -> Unit) {
        viewModelScope.launch {
            session.marcarOnboarding()
            onListo()
        }
    }
}