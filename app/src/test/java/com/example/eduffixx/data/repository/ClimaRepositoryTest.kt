package com.example.eduffixx.data.repository

import com.example.eduffixx.data.remote.ClimaApiService
import com.example.eduffixx.data.remote.dto.ClimaResponse
import com.example.eduffixx.data.remote.dto.CurrentWeatherDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class ClimaRepositoryTest {

    private lateinit var climaApiService: ClimaApiService
    private lateinit var repository: ClimaRepository

    private val climaDetailsDto = CurrentWeatherDto(temperature = 22.5, windspeed = 12.0, weathercode = 1)
    private val climaResponseDto = ClimaResponse(currentWeather = climaDetailsDto)

    @Before
    fun setUp() {
        climaApiService = mockk()
        repository = ClimaRepository(climaApiService)
    }

    @Test
    fun `obtenerClimaActual devuelve Exito cuando la API responde correctamente`() = runTest {
        coEvery { climaApiService.obtenerClimaSanBernardo() } returns Response.success(climaResponseDto)

        val resultado = repository.obtenerClimaActual()

        assertTrue(resultado is Resultado.Exito)
        assertEquals(22.5, (resultado as Resultado.Exito).datos.temperature, 0.01)
    }

    @Test
    fun `obtenerClimaActual devuelve Error cuando la respuesta HTTP no es exitosa`() = runTest {
        coEvery { climaApiService.obtenerClimaSanBernardo() } returns Response.error(503, "Service Unavailable".toResponseBody(null))

        val resultado = repository.obtenerClimaActual()

        assertTrue(resultado is Resultado.Error)
        assertEquals("No se pudo obtener el clima (503)", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `obtenerClimaActual devuelve Error cuando el cuerpo de la respuesta es nulo`() = runTest {
        coEvery { climaApiService.obtenerClimaSanBernardo() } returns Response.success(null)

        val resultado = repository.obtenerClimaActual()

        assertTrue(resultado is Resultado.Error)
        assertEquals("No se pudo obtener el clima (200)", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `obtenerClimaActual devuelve Error cuando ocurre una excepcion de red`() = runTest {
        coEvery { climaApiService.obtenerClimaSanBernardo() } throws Exception("Sin red")

        val resultado = repository.obtenerClimaActual()

        assertTrue(resultado is Resultado.Error)
        assertEquals("Sin conexión a API externa", (resultado as Resultado.Error).mensaje)
    }
}
