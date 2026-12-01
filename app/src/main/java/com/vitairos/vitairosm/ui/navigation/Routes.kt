package com.vitairos.vitairosm.ui.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PIN = "pin"
    const val HOME = "home"
    const val PROF_HOME = "prof_home"
    const val CHECKIN = "checkin?id={id}"
    const val HISTORY = "history"
    const val CHAT = "chat"
    const val RESPIRACION = "respiracion"
    const val RESOURCES = "resources"
    const val PROFESSIONALS = "professionals"
    const val BOOKING = "booking/{id}"
    const val APPOINTMENTS = "appointments"
    const val CRISIS = "crisis"
    const val PROFILE = "profile"

    fun checkin(id: Long = -1L) = "checkin?id=$id"
    fun booking(id: Long) = "booking/$id"

    val SIN_BARRAS = setOf(ONBOARDING, LOGIN, REGISTER, PIN, CRISIS)
    val PRINCIPALES = setOf(HOME, CHECKIN, CHAT, PROFESSIONALS, PROFILE)

    fun titulo(ruta: String?): String = when (ruta) {
        HOME -> "Inicio"
        PROF_HOME -> "Panel profesional (demo)"
        CHECKIN -> "Check-in"
        HISTORY -> "Mi bitácora"
        CHAT -> "Hablar con VITAIROS-M"
        RESPIRACION -> "Respiración guiada"
        RESOURCES -> "Biblioteca"
        PROFESSIONALS -> "Profesionales"
        BOOKING -> "Agendar cita"
        APPOINTMENTS -> "Mis citas"
        PROFILE -> "Perfil y ajustes"
        else -> ""
    }
}