package com.vitairos.vitairosm.util

import java.text.Normalizer

object CrisisDetector {
    private val SENALES = listOf(
        "suicid", "quitarme la vida", "quiero morir", "quiero morirme", "no quiero vivir",
        "no quiero seguir viviendo", "acabar con mi vida", "terminar con mi vida",
        "matarme", "hacerme dano", "no aguanto mas", "desaparecer para siempre"
    )
    private val DIACRITICOS = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun normalizar(texto: String): String =
        DIACRITICOS.replace(Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD), "")

    fun detectar(texto: String): Boolean {
        val t = normalizar(texto)
        return SENALES.any { t.contains(it) }
    }
}