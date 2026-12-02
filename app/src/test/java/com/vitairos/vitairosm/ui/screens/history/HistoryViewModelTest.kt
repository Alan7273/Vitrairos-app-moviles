package com.vitairos.vitairosm.ui.screens.history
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
class HistoryViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    @Test fun expone_registros_y_resumen_semanal() = runTest {
        val repo = mockk<CheckInRepository>()
        val session = mockk<SessionManager>()
        every { session.userId } returns flowOf(1L)
        every { repo.historial(1L) } returns flowOf(listOf(TestData.checkIn(id = 1), TestData.checkIn(id = 2)))
        val s = HistoryViewModel(repo, session).state.first { it.registros.isNotEmpty() }
        assertEquals(2, s.registros.size)
        assertEquals(7, s.semana.size)
    }
}
