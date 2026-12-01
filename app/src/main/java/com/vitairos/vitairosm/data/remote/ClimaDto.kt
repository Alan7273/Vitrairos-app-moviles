package com.vitairos.vitairosm.data.remote

import com.google.gson.annotations.SerializedName

data class ClimaResponse(val current: ClimaActual?)

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double?,
    @SerializedName("weather_code") val codigo: Int?,
    @SerializedName("is_day") val esDia: Int?
)