package com.example.eduffixx.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ClimaResponse(
    @SerializedName("current_weather")
    val currentWeather: CurrentWeatherDto
)

data class CurrentWeatherDto(
    val temperature: Double,
    val windspeed: Double,
    val weathercode: Int
)