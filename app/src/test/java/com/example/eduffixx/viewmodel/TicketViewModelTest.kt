package com.example.eduffixx.viewmodel

import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.TicketRepository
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
class TicketViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var ticketRepository: TicketRepository
    private lateinit var viewModel: TicketViewModel

    private val ticketEjemplo = Ticket(1, "Ventana rota", "Sala 2A", "Vidrio quebrado", "Pendiente")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        ticketRepository = mockk()
        viewModel = TicketViewModel(ticketRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarTickets exitoso llena la lista de tickets`() = runTest {
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(listOf(ticketEjemplo))

        viewModel.cargarTickets()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.tickets.size)
        assertEquals("Ventana rota", viewModel.uiState.value.tickets[0].titulo)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `cargarTickets con error muestra mensajeError`() = runTest {
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Error("Error al conectar con servidor")

        viewModel.cargarTickets()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Error al conectar con servidor", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `crearTicket con campos vacios establece error`() {
        viewModel.crearTicket("", "", "")

        assertEquals("Por favor, completa todos los campos.", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `crearTicket exitoso agrega reporte y llama onExito`() = runTest {
        coEvery { ticketRepository.crearTicket(any()) } returns Resultado.Exito(ticketEjemplo)
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(listOf(ticketEjemplo))

        var exitoLlamado = false
        viewModel.crearTicket("Silla rota", "Patio", "Tiene una pata suelta") { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(exitoLlamado)
        assertEquals("Reporte enviado con éxito", viewModel.uiState.value.mensajeExito)
    }

    @Test
    fun `eliminarTicket muestra mensajeExito`() = runTest {
        coEvery { ticketRepository.eliminarTicket(1) } returns Resultado.Exito(Unit)
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(emptyList())

        viewModel.eliminarTicket(1)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Reporte eliminado", viewModel.uiState.value.mensajeExito)
    }
}
