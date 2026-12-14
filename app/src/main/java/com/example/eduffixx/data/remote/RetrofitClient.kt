package com.example.eduffixx.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // IP de la máquina anfitriona en la red Wi-Fi local para conectar desde dispositivos físicos y emuladores
    const val USUARIOS_BASE_URL = "https://edufix-back.onrender.com/"
    const val TICKETS_BASE_URL = "https://edufix-back-ticket.onrender.com/"
    const val CLIMA_EXTERNAL_BASE_URL = "https://api.open-meteo.com/"
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun createUsuarioApiService(baseUrl: String = USUARIOS_BASE_URL): UsuarioApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuarioApiService::class.java)
    }

    fun createTicketApiService(baseUrl: String = TICKETS_BASE_URL): TicketApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TicketApiService::class.java)
    }

    fun createClimaApiService(baseUrl: String = CLIMA_EXTERNAL_BASE_URL): ClimaApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClimaApiService::class.java)
    }
}
