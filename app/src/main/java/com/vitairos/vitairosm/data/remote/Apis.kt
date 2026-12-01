package com.vitairos.vitairosm.data.remote

import retrofit2.http.*

interface CheckInApi {
    @GET("api/checkins")
    suspend fun listar(@Query("usuarioEmail") usuarioEmail: String): List<CheckInDto>

    @GET("api/checkins/{id}")
    suspend fun obtener(@Path("id") id: Long): CheckInDto

    @POST("api/checkins")
    suspend fun crear(@Body dto: CheckInDto): CheckInDto

    @PUT("api/checkins/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body dto: CheckInDto): CheckInDto

    @DELETE("api/checkins/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

interface CitaApi {
    @GET("api/citas")
    suspend fun listar(@Query("usuarioEmail") usuarioEmail: String): List<CitaDto>

    @GET("api/citas/{id}")
    suspend fun obtener(@Path("id") id: Long): CitaDto

    @POST("api/citas")
    suspend fun crear(@Body dto: CitaDto): CitaDto

    @PUT("api/citas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body dto: CitaDto): CitaDto

    @DELETE("api/citas/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun actual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") current: String
    ): ClimaResponse
}