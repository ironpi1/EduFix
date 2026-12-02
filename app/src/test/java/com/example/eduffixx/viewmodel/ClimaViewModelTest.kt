package com.example.eduffixx.viewmodel

import com.example.eduffixx.data.remote.dto.CurrentWeatherDto
import com.example.eduffixx.data.repository.ClimaRepository
import com.example.eduffixx.data.repository.Resultado
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var climaRepository: ClimaRepository
    private lateinit var viewModel: ClimaViewModel

    private val climaDetailsDto = CurrentWeatherDto(temperature = 18.5, windspeed = 10.0, weathercode = 0)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        climaRepository = mockk()
        viewModel = ClimaViewModel(climaRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `estado inicial de ClimaViewModel es vacio`() {
        val state = viewModel.uiState.value
        assertNull(state.clima)
        assertFalse(state.cargando)
        assertNull(state.mensajeError)
    }

    @Test
    fun `cargarClimaSanBernardo exitoso asigna clima en uiState`() = runTest {
        coEvery { climaRepository.obtenerClimaActual() } returns Resultado.Exito(climaDetailsDto)

        viewModel.cargarClimaSanBernardo()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.clima)
        assertEquals(18.5, state.clima!!.temperature, 0.01)
        assertFalse(state.cargando)
        assertNull(state.mensajeError)
    }

    @Test
    fun `cargarClimaSanBernardo con error asigna mensajeError sin romper la app`() = runTest {
        coEvery { climaRepository.obtenerClimaActual() } returns Resultado.Error("Sin conexión a API externa")

        viewModel.cargarClimaSanBernardo()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.clima)
        assertFalse(state.cargando)
        assertEquals("Sin conexión a API externa", state.mensajeError)
    }
}
