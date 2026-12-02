package com.example.eduffixx.data.remote

import com.example.eduffixx.data.remote.dto.ClimaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApiService {
    @GET("v1/forecast")
    suspend fun obtenerClimaSanBernardo(
        @Query("latitude") latitud: Double = -33.5922,
        @Query("longitude") longitud: Double = -70.6996,
        @Query("current_weather") actual: Boolean = true
    ): Response<ClimaResponse>
}