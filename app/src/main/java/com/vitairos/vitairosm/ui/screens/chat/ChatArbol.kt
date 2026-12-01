package com.vitairos.vitairosm.ui.screens.chat

enum class AccionPaso { RESPIRAR, RECURSOS, PROFESIONALES, CHECKIN }

data class Opcion(val label: String, val destino: String)
data class ProximoPaso(val explicacion: String, val boton: String, val accion: AccionPaso)
data class ChatNode(
    val id: String,
    val texto: String,
    val opciones: List<Opcion> = emptyList(),
    val proximoPaso: ProximoPaso? = null
)

object ChatArbol {
    const val INICIO = "inicio"

    private val nodos: Map<String, ChatNode> = listOf(
        ChatNode(
            "inicio",
            "Hola, estoy aquí para orientarte con acciones generales de autocuidado. No hago diagnósticos ni reemplazo a un profesional. ¿Qué te gustaría trabajar ahora?",
            listOf(
                Opcion("Siento estrés", "estres"), Opcion("Me cuesta dormir", "sueno"),
                Opcion("Me siento sobrecargado/a", "sobrecarga"), Opcion("Me siento desanimado/a", "animo"),
                Opcion("Quiero hablar con un profesional", "profesional")
            )
        ),
        ChatNode("estres", "Gracias por contarlo. Si te sirve, podemos empezar con algo breve. ¿Qué te gustaría probar?",
            listOf(Opcion("Respiración guiada", "paso_respirar"), Opcion("Escribir lo que me preocupa", "paso_escribir"),
                Opcion("Ver recursos sobre estrés", "paso_recursos"))),
        ChatNode("sueno", "Dormir mal puede pesar mucho durante el día. ¿Qué te gustaría revisar?",
            listOf(Opcion("Una pausa para relajarme", "paso_respirar"), Opcion("Hábitos para descansar mejor", "paso_recursos"),
                Opcion("Registrar cómo me siento", "paso_checkin"))),
        ChatNode("sobrecarga", "Cuando todo se acumula, ayuda achicar el problema. ¿Cómo prefieres avanzar?",
            listOf(Opcion("Elegir una tarea pequeña", "paso_tarea"), Opcion("Respirar un momento", "paso_respirar"),
                Opcion("Ver recursos para ordenarme", "paso_recursos"))),
        ChatNode("animo", "Gracias por decírmelo. No tienes que resolverlo todo hoy. ¿Qué te gustaría hacer?",
            listOf(Opcion("Registrar cómo me siento", "paso_checkin"), Opcion("Pensar en alguien de confianza", "paso_apoyo"),
                Opcion("Ver profesionales disponibles", "paso_prof"))),
        ChatNode("profesional", "Puedes explorar profesionales de demostración, ver su ficha y solicitar una cita. ¿Te gustaría hacerlo?",
            listOf(Opcion("Sí, explorar profesionales", "paso_prof"), Opcion("Primero registrar cómo me siento", "paso_checkin"))),

        ChatNode("paso_respirar", "Una pausa de respiración puede ayudarte a bajar un poco la intensidad del momento.",
            proximoPaso = ProximoPaso("Dura cerca de un minuto y puedes detenerte cuando quieras.", "Hacer actividad", AccionPaso.RESPIRAR)),
        ChatNode("paso_escribir", "Escribir lo que te preocupa puede ayudarte a ordenarlo.",
            proximoPaso = ProximoPaso("Puedes anotarlo en la nota de un check-in, solo para ti.", "Registrar check-in", AccionPaso.CHECKIN)),
        ChatNode("paso_recursos", "Tengo lecturas breves que podrían servirte.",
            proximoPaso = ProximoPaso("Son textos de 1 a 2 minutos, con ideas simples y de bajo riesgo.", "Ver recurso", AccionPaso.RECURSOS)),
        ChatNode("paso_tarea", "Una sola tarea pequeña puede ser suficiente para retomar el ritmo.",
            proximoPaso = ProximoPaso("Elige algo de unos 10 minutos y empieza por ahí. Después puedes registrar cómo te fue.", "Registrar check-in", AccionPaso.CHECKIN)),
        ChatNode("paso_checkin", "Registrar cómo te sientes te ayuda a ver tu propio proceso.",
            proximoPaso = ProximoPaso("Toma menos de un minuto y solo el ánimo es obligatorio.", "Hacer check-in", AccionPaso.CHECKIN)),
        ChatNode("paso_apoyo", "Apoyarte en alguien cercano puede hacer más liviano el momento.",
            proximoPaso = ProximoPaso("En la biblioteca hay una guía breve sobre cómo pedir apoyo a tu red.", "Ver recurso", AccionPaso.RECURSOS)),
        ChatNode("paso_prof", "Puedes revisar profesionales y elegir un bloque horario que te acomode.",
            proximoPaso = ProximoPaso("Verás fichas de demostración y podrás decidir si compartes un resumen de tu contexto.", "Explorar profesionales", AccionPaso.PROFESIONALES))
    ).associateBy { it.id }

    fun nodo(id: String): ChatNode = nodos[id] ?: nodos.getValue(INICIO)
}