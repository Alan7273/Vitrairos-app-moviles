package com.vitairos.vitairosm.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vitairos.vitairosm.ui.appContainer
import com.vitairos.vitairosm.ui.components.BotonAyuda
import com.vitairos.vitairosm.ui.screens.appointments.AppointmentsScreen
import com.vitairos.vitairosm.ui.screens.auth.LoginScreen
import com.vitairos.vitairosm.ui.screens.auth.PinScreen
import com.vitairos.vitairosm.ui.screens.auth.RegisterScreen
import com.vitairos.vitairosm.ui.screens.chat.ChatScreen
import com.vitairos.vitairosm.ui.screens.chat.RespiracionScreen
import com.vitairos.vitairosm.ui.screens.checkin.CheckInScreen
import com.vitairos.vitairosm.ui.screens.crisis.CrisisScreen
import com.vitairos.vitairosm.ui.screens.history.HistoryScreen
import com.vitairos.vitairosm.ui.screens.home.HomeScreen
import com.vitairos.vitairosm.ui.screens.onboarding.OnboardingScreen
import com.vitairos.vitairosm.ui.screens.professionals.BookingScreen
import com.vitairos.vitairosm.ui.screens.professionals.ProfessionalHomeScreen
import com.vitairos.vitairosm.ui.screens.professionals.ProfessionalsScreen
import com.vitairos.vitairosm.ui.screens.profile.ProfileScreen
import com.vitairos.vitairosm.ui.screens.resources.ResourcesScreen
import com.vitairos.vitairosm.ui.theme.BlancoBase
import com.vitairos.vitairosm.util.Constantes
import kotlinx.coroutines.flow.first

private data class Destino(val ruta: String, val etiqueta: String, val icono: ImageVector)

private val DESTINOS = listOf(
    Destino(Routes.HOME, "Inicio", Icons.Filled.Home),
    Destino(Routes.checkin(), "Check-in", Icons.Filled.Favorite),
    Destino(Routes.CHAT, "Hablar", Icons.Filled.Face),
    Destino(Routes.PROFESSIONALS, "Profesionales", Icons.Filled.Person),
    Destino(Routes.PROFILE, "Perfil", Icons.Filled.Settings)
)

private fun NavController.irAHome(rol: String) {
    navigate(if (rol == Constantes.ROL_PROFESIONAL) Routes.PROF_HOME else Routes.HOME) {
        popUpTo(graph.id) { inclusive = true }
    }
}

private fun NavController.irALogin() {
    navigate(Routes.LOGIN) { popUpTo(graph.id) { inclusive = true } }
}

@Composable
fun AppRoot() {
    val container = appContainer()
    val inicio by produceState<String?>(initialValue = null) {
        container.seedJob.join()
        val onboarding = container.session.onboardingDone.first()
        val uid = container.session.userId.first()
        val usuario = uid?.let { container.usuarioRepo.observar(it).first() }
        value = when {
            !onboarding -> Routes.ONBOARDING
            usuario == null -> Routes.LOGIN
            usuario.pinActivo -> Routes.PIN
            usuario.rol == Constantes.ROL_PROFESIONAL -> Routes.PROF_HOME
            else -> Routes.HOME
        }
    }
    val destino = inicio
    if (destino == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        AppNavHost(destino)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(inicio: String) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val conTop = ruta != null && ruta !in Routes.SIN_BARRAS
    val conBottom = ruta in Routes.PRINCIPALES

    Scaffold(
        topBar = {
            if (conTop) {
                TopAppBar(
                    title = { Text(Routes.titulo(ruta)) },
                    navigationIcon = {
                        if (ruta != Routes.HOME && ruta != Routes.PROF_HOME) {
                            IconButton(onClick = { nav.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                    actions = { if (ruta != Routes.PROF_HOME) BotonAyuda { nav.navigate(Routes.CRISIS) } }
                )
            }
        },
        bottomBar = {
            if (conBottom) {
                NavigationBar(containerColor = BlancoBase) {
                    DESTINOS.forEach { d ->
                        val patron = if (d.etiqueta == "Check-in") Routes.CHECKIN else d.ruta
                        NavigationBarItem(
                            selected = ruta == patron,
                            onClick = {
                                nav.navigate(d.ruta) {
                                    popUpTo(Routes.HOME)
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(d.icono, contentDescription = null) },
                            label = { Text(d.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = inicio, modifier = Modifier.padding(padding)) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(onListo = { nav.navigate(Routes.LOGIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } } })
            }
            composable(Routes.LOGIN) {
                LoginScreen(onRegistro = { nav.navigate(Routes.REGISTER) }, onExito = { rol -> nav.irAHome(rol) })
            }
            composable(Routes.REGISTER) {
                RegisterScreen(onVolver = { nav.popBackStack() }, onExito = { rol -> nav.irAHome(rol) })
            }
            composable(Routes.PIN) {
                PinScreen(onExito = { rol -> nav.irAHome(rol) }, onSalir = { nav.irALogin() })
            }
            composable(Routes.HOME) {
                HomeScreen(
                    onCheckIn = { nav.navigate(Routes.checkin()) },
                    onHablar = { nav.navigate(Routes.CHAT) },
                    onHistorial = { nav.navigate(Routes.HISTORY) },
                    onRecursos = { nav.navigate(Routes.RESOURCES) },
                    onCitas = { nav.navigate(Routes.APPOINTMENTS) },
                    onRespirar = { nav.navigate(Routes.RESPIRACION) }
                )
            }
            composable(
                Routes.CHECKIN,
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
            ) { e ->
                CheckInScreen(
                    id = e.arguments?.getLong("id") ?: -1L,
                    onHome = { nav.popBackStack(Routes.HOME, inclusive = false) },
                    onCrisis = { nav.navigate(Routes.CRISIS) },
                    onRespirar = { nav.navigate(Routes.RESPIRACION) },
                    onHablar = { nav.navigate(Routes.CHAT) }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onAbrir = { id -> nav.navigate(Routes.checkin(id)) }, onNuevo = { nav.navigate(Routes.checkin()) })
            }
            composable(Routes.CHAT) {
                ChatScreen(
                    onCrisis = { nav.navigate(Routes.CRISIS) },
                    onRespirar = { nav.navigate(Routes.RESPIRACION) },
                    onRecursos = { nav.navigate(Routes.RESOURCES) },
                    onProfesionales = { nav.navigate(Routes.PROFESSIONALS) },
                    onCheckIn = { nav.navigate(Routes.checkin()) },
                    onHome = { nav.popBackStack(Routes.HOME, inclusive = false) }
                )
            }
            composable(Routes.RESPIRACION) { RespiracionScreen(onTerminar = { nav.popBackStack() }) }
            composable(Routes.RESOURCES) { ResourcesScreen() }
            composable(Routes.PROFESSIONALS) {
                ProfessionalsScreen(onElegir = { id -> nav.navigate(Routes.booking(id)) })
            }
            composable(
                Routes.BOOKING,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { e ->
                BookingScreen(
                    id = e.arguments?.getLong("id") ?: 0L,
                    onListo = { nav.navigate(Routes.APPOINTMENTS) { popUpTo(Routes.HOME) } }
                )
            }
            composable(Routes.APPOINTMENTS) {
                AppointmentsScreen(onExplorar = { nav.navigate(Routes.PROFESSIONALS) })
            }
            composable(Routes.CRISIS) {
                CrisisScreen(onVolver = { nav.popBackStack() }, onProfesionales = { nav.navigate(Routes.PROFESSIONALS) })
            }
            composable(Routes.PROFILE) { ProfileScreen(onCerrada = { nav.irALogin() }) }
            composable(Routes.PROF_HOME) { ProfessionalHomeScreen(onCerrada = { nav.irALogin() }) }
        }
    }
}