package com.example.eduffixx.data.repository

import com.example.eduffixx.data.remote.ClimaApiService
import com.example.eduffixx.data.remote.RetrofitClient
import com.example.eduffixx.data.remote.dto.CurrentWeatherDto

class ClimaRepository(
    private val apiService: ClimaApiService = RetrofitClient.createClimaApiService()
) {
    suspend fun obtenerClimaActual(): Resultado<CurrentWeatherDto> {
        return try {
            val response = apiService.obtenerClimaSanBernardo()
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.currentWeather)
            } else {
                Resultado.Error("No se pudo obtener el clima (${response.code()})")
            }
        } catch (e: Exception) {
            Resultado.Error("Sin conexión a API externa")
        }
    }
}