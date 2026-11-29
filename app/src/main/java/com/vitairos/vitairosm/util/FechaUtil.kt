package com.vitairos.vitairosm.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FechaUtil {
    private val LOCALE: Locale = Locale.forLanguageTag("es-CL")
    const val DIA_MS = 86_400_000L

    fun fechaHora(ms: Long): String = SimpleDateFormat("dd MMM yyyy · HH:mm", LOCALE).format(Date(ms))
    fun fechaCorta(ms: Long): String = SimpleDateFormat("EEE dd MMM", LOCALE).format(Date(ms))
    fun hora(ms: Long): String = SimpleDateFormat("HH:mm", LOCALE).format(Date(ms))
    fun bloque(ms: Long): String = "${fechaCorta(ms)} · ${hora(ms)}"
    fun letraDia(ms: Long): String = SimpleDateFormat("EEE", LOCALE).format(Date(ms)).take(3)

    fun inicioDelDia(ms: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = ms
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun haceDias(n: Int, desde: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = inicioDelDia(desde)
            add(Calendar.DAY_OF_YEAR, -n)
        }.timeInMillis

    fun calcularRacha(fechas: List<Long>, hoy: Long = System.currentTimeMillis()): Int {
        val dias = fechas.map { inicioDelDia(it) }.toSet()
        var cursor = inicioDelDia(hoy)
        if (cursor !in dias) cursor = haceDias(1, hoy)
        var racha = 0
        while (cursor in dias) {
            racha++
            cursor = haceDias(1, cursor)
        }
        return racha
    }

    /** Bloques horarios simulados: próximos 7 días a las 10:00, 15:00 y 17:00 */
    fun generarBloques(desde: Long = System.currentTimeMillis()): List<Long> {
        val lista = mutableListOf<Long>()
        for (d in 1..7) {
            for (h in listOf(10, 15, 17)) {
                lista.add(
                    Calendar.getInstance().apply {
                        timeInMillis = inicioDelDia(desde)
                        add(Calendar.DAY_OF_YEAR, d)
                        set(Calendar.HOUR_OF_DAY, h)
                    }.timeInMillis
                )
            }
        }
        return lista
    }
}