package com.vitairos.vitairosm.ui.screens.onboarding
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

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    @Test fun aceptar_marca_el_onboarding_y_continua() {
        val session = mockk<SessionManager>()
        coEvery { session.marcarOnboarding() } just Runs
        var listo = false
        OnboardingViewModel(session).aceptar { listo = true }
        coVerify { session.marcarOnboarding() }
        assertTrue(listo)
    }
}
