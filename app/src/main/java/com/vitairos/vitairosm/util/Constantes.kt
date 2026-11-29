package com.vitairos.vitairosm.util

object Constantes {
    const val ROL_USUARIO = "USUARIO"
    const val ROL_PROFESIONAL = "PROFESIONAL"

    const val ESTADO_SOLICITADA = "SOLICITADA"
    const val ESTADO_CONFIRMADA = "CONFIRMADA"
    const val ESTADO_REPROGRAMADA = "REPROGRAMADA"
    const val ESTADO_CANCELADA = "CANCELADA"
    const val ESTADO_REALIZADA = "REALIZADA"
    val ESTADOS_ACTIVOS = listOf(ESTADO_SOLICITADA, ESTADO_CONFIRMADA, ESTADO_REPROGRAMADA)

    val CATEGORIAS = listOf(
        "Estudios/Académico", "Trabajo", "Relaciones/Pareja", "Familia",
        "Sueño/Descanso", "Salud/Bienestar", "Otro"
    )
    val ETIQUETAS = listOf("Ansiedad", "Frustración", "Cansancio", "Calma", "Gratitud")
    val AREAS = listOf("Estrés", "Sueño", "Relaciones", "Trabajo", "Organización")
    val AVATARES = listOf("🌱", "🌿", "🌊", "☀️", "🌙", "⭐")

    const val DEMO_EMAIL = "demo@vitairos.cl"
    const val DEMO_PASS = "demo123"
    const val PROF_EMAIL = "profesional@vitairos.cl"
    const val PROF_PASS = "demo123"

    const val FONO_PREVENCION = "*4141"
    const val SALUD_RESPONDE = "6003607777"
    const val EMERGENCIAS = "131"

    const val DISCLAIMER =
        "VITAIROS-M es una herramienta de orientación y acompañamiento general. No realiza diagnósticos, " +
                "no prescribe tratamientos, no entrega terapia y no reemplaza la atención de profesionales de salud. " +
                "Si existe riesgo inmediato o una emergencia, busca ayuda presencial y utiliza los canales oficiales " +
                "de emergencia disponibles en Chile."
}