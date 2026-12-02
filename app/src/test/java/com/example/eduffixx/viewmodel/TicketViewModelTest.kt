package com.example.eduffixx.viewmodel

import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.TicketRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var ticketRepository: TicketRepository
    private lateinit var viewModel: TicketViewModel

    private val ticketEjemplo = Ticket(1, "Ventana rota", "Sala 2A", "Vidrio quebrado", "Pendiente")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        ticketRepository = mockk(relaxed = true)
        coEvery { ticketRepository.ticketsFlow } returns flowOf(listOf(ticketEjemplo))
        viewModel = TicketViewModel(ticketRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `observa la lista de tickets desde Room`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.tickets.size)
        assertEquals("Ventana rota", viewModel.uiState.value.tickets[0].titulo)
    }

    @Test
    fun `crearTicket con campos vacios establece error`() {
        viewModel.crearTicket("", "", "", null, hayInternet = true)

        assertEquals("Por favor, completa todos los campos.", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `crearTicket exitoso llama al repositorio`() = runTest {
        coEvery { ticketRepository.crearTicket(any(), true) } returns Resultado.Exito(Unit)

        var exitoLlamado = false
        viewModel.crearTicket("Silla rota", "Patio", "Tiene una pata suelta", null, hayInternet = true) {
            exitoLlamado = true
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(exitoLlamado)
        assertEquals("Reporte enviado con éxito", viewModel.uiState.value.mensajeExito)
    }

    @Test
    fun `eliminarTicket borra el reporte`() = runTest {
        coEvery { ticketRepository.eliminarTicket(1, true) } returns Unit

        viewModel.eliminarTicket(1, hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Reporte eliminado", viewModel.uiState.value.mensajeExito)
        coVerify { ticketRepository.eliminarTicket(1, true) }
    }
}
