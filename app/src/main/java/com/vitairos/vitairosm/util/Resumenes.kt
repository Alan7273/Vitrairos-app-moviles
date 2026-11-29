package com.vitairos.vitairosm.util

import com.vitairos.vitairosm.data.local.entity.CheckInEntity

data class DiaAnimo(val etiqueta: String, val promedio: Float?)

object Resumenes {
    fun semana(registros: List<CheckInEntity>, hoy: Long = System.currentTimeMillis()): List<DiaAnimo> =
        (6 downTo 0).map { i ->
            val ini = FechaUtil.haceDias(i, hoy)
            val fin = FechaUtil.haceDias(i - 1, hoy)
            val delDia = registros.filter { it.fecha in ini until fin }
            DiaAnimo(
                FechaUtil.letraDia(ini),
                if (delDia.isEmpty()) null else delDia.map { it.animo }.average().toFloat()
            )
        }

    fun contexto(alias: String, registros: List<CheckInEntity>, motivo: String): String {
        if (registros.isEmpty())
            return "Persona: $alias. Sin registros en los últimos 7 días. Motivo indicado: $motivo."
        val prom = registros.map { it.animo }.average()
        val cats = registros.mapNotNull { it.categoria }
            .groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }.take(3).joinToString(", ") { it.key }
        val etqs = registros.flatMap { it.etiquetas.split(",") }
            .filter { it.isNotBlank() }.distinct().take(5).joinToString(", ")
        return buildString {
            append("Persona: $alias. ")
            append("Últimos 7 días: ${registros.size} registro(s); ánimo autorreportado promedio ${"%.1f".format(prom)} de 5. ")
            if (cats.isNotBlank()) append("Contextos frecuentes: $cats. ")
            if (etqs.isNotBlank()) append("Emociones mencionadas: $etqs. ")
            append("Motivo indicado: $motivo. ")
            append("Resumen informativo basado solo en lo que la persona registró; no es un diagnóstico.")
        }
    }
}