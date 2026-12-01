package com.vitairos.vitairosm.data.repository

import com.vitairos.vitairosm.data.remote.ClimaApi
import com.vitairos.vitairosm.domain.model.Clima
import kotlin.math.roundToInt

class ClimaRepository(private val api: ClimaApi) {

    suspend fun obtener(): Result<Clima> = runCatching {
        val actual = api.actual(LATITUD, LONGITUD, "temperature_2m,weather_code,is_day").current
            ?: error("Sin datos de clima")
        traducir(actual.temperatura ?: error("Sin temperatura"), actual.codigo ?: 0)
    }

    companion object {
        // Coordenadas fijas de la sede (el caso indica que no se usa ubicación)
        const val LATITUD = -33.0472
        const val LONGITUD = -71.6127

        fun traducir(temperatura: Double, codigo: Int): Clima {
            val (descripcion, adverso) = when (codigo) {
                0 -> "Despejado" to false
                1, 2, 3 -> "Parcialmente nublado" to false
                45, 48 -> "Con niebla" to false
                in 51..67, in 80..82 -> "Con lluvia" to true
                in 71..77, 85, 86 -> "Con nieve" to true
                in 95..99 -> "Tormenta" to true
                else -> "Variable" to false
            }
            val sugerencia = if (adverso)
                "Hoy conviene una pausa bajo techo. Si te sirve, prueba la respiración guiada."
            else
                "Si te sirve, sal unos 5 minutos a tomar aire. Una pausa corta cuenta."
            return Clima(temperatura.roundToInt(), descripcion, sugerencia)
        }
    }
}