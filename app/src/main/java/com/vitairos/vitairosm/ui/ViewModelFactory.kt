package com.vitairos.vitairosm.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vitairos.vitairosm.AppContainer
import com.vitairos.vitairosm.VitairosApp
import com.vitairos.vitairosm.ui.screens.appointments.AppointmentsViewModel
import com.vitairos.vitairosm.ui.screens.auth.AuthViewModel
import com.vitairos.vitairosm.ui.screens.auth.PinViewModel
import com.vitairos.vitairosm.ui.screens.checkin.CheckInViewModel
import com.vitairos.vitairosm.ui.screens.chat.ChatViewModel
import com.vitairos.vitairosm.ui.screens.crisis.CrisisViewModel
import com.vitairos.vitairosm.ui.screens.history.HistoryViewModel
import com.vitairos.vitairosm.ui.screens.home.HomeViewModel
import com.vitairos.vitairosm.ui.screens.onboarding.OnboardingViewModel
import com.vitairos.vitairosm.ui.screens.professionals.BookingViewModel
import com.vitairos.vitairosm.ui.screens.professionals.ProfessionalHomeViewModel
import com.vitairos.vitairosm.ui.screens.professionals.ProfessionalsViewModel
import com.vitairos.vitairosm.ui.screens.profile.ProfileViewModel
import com.vitairos.vitairosm.ui.screens.resources.ResourcesViewModel

class VmFactory(private val c: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> OnboardingViewModel(c.session)
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(c.usuarioRepo, c.session)
        modelClass.isAssignableFrom(PinViewModel::class.java) -> PinViewModel(c.usuarioRepo, c.session)
        modelClass.isAssignableFrom(HomeViewModel::class.java) ->
            HomeViewModel(c.usuarioRepo, c.checkInRepo, c.citaRepo, c.climaRepo, c.session)
        modelClass.isAssignableFrom(CheckInViewModel::class.java) -> CheckInViewModel(c.checkInRepo, c.session)
        modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(c.checkInRepo, c.session)
        modelClass.isAssignableFrom(ChatViewModel::class.java) -> ChatViewModel(c.session)
        modelClass.isAssignableFrom(ProfessionalsViewModel::class.java) -> ProfessionalsViewModel(c.profesionalRepo)
        modelClass.isAssignableFrom(BookingViewModel::class.java) ->
            BookingViewModel(c.profesionalRepo, c.citaRepo, c.checkInRepo, c.usuarioRepo, c.session)
        modelClass.isAssignableFrom(AppointmentsViewModel::class.java) ->
            AppointmentsViewModel(c.citaRepo, c.profesionalRepo, c.session)
        modelClass.isAssignableFrom(ProfessionalHomeViewModel::class.java) ->
            ProfessionalHomeViewModel(c.citaRepo, c.profesionalRepo, c.usuarioRepo)
        modelClass.isAssignableFrom(ResourcesViewModel::class.java) -> ResourcesViewModel(c.recursoRepo)
        modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(c.usuarioRepo, c.session)
        modelClass.isAssignableFrom(CrisisViewModel::class.java) -> CrisisViewModel(c.usuarioRepo, c.session)
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}

@Composable
fun appContainer(): AppContainer =
    (LocalContext.current.applicationContext as VitairosApp).container

@Composable
inline fun <reified T : ViewModel> vitairosViewModel(): T =
    viewModel<T>(factory = VmFactory(appContainer()))