package com.vitairos.vitairosm.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.vitairos.vitairosm.BuildConfig

object ApiClient {
    // 10.0.2.2 = el PC desde el emulador. En un celular real usa la IP de tu PC, ej: http://192.168.1.50:8081/
    private val URL_CHECKINS = "http://10.0.2.2:8081/"
    private val URL_CITAS = "http://10.0.2.2:8082/"
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                else HttpLoggingInterceptor.Level.NONE
            })
            .build()
    }

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val checkIns: CheckInApi by lazy { retrofit(URL_CHECKINS).create(CheckInApi::class.java) }
    val citas: CitaApi by lazy { retrofit(URL_CITAS).create(CitaApi::class.java) }
    val clima: ClimaApi by lazy { retrofit(URL_CLIMA).create(ClimaApi::class.java) }
}