package com.example.eduffixx

import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.dto.CurrentWeatherDto
import com.example.eduffixx.data.repository.ClimaRepository
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.TicketRepository
import com.example.eduffixx.viewmodel.TicketViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var ticketRepository: TicketRepository
    private lateinit var climaRepository: ClimaRepository
    private lateinit var viewModel: TicketViewModel

    @Before
    fun setUp() {
        ticketRepository = mockk()
        climaRepository = mockk()
        coEvery { climaRepository.obtenerClimaActual() } returns Resultado.Exito(
            CurrentWeatherDto(temperature = 22.5, windspeed = 12.0, weathercode = 0)
        )
        viewModel = TicketViewModel(ticketRepository, climaRepository)
    }

    @Test
    fun `cargarTickets actualiza lista de tickets y clima externo correctamente`() = runTest {
        val listaFake = listOf(
            Ticket(id = 1, titulo = "Silla rota", ubicacion = "Sala 4B", descripcion = "Pata quebrada"),
            Ticket(id = 2, titulo = "Fuga de agua", ubicacion = "Baño 1er piso", descripcion = "Llave goteando")
        )
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(listaFake)

        viewModel.cargarTickets()

        val state = viewModel.uiState.value
        assertFalse(state.cargando)
        assertEquals(2, state.tickets.size)
        assertEquals("Silla rota", state.tickets[0].titulo)
        assertEquals("22.5°C", state.temperaturaSanBernardo)
        assertTrue(state.condicionClima!!.contains("Despejado"))
    }

    @Test
    fun `cargarTickets muestra mensajeError cuando falla el servidor`() = runTest {
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Error("Error de conexión", 500)

        viewModel.cargarTickets()

        val state = viewModel.uiState.value
        assertFalse(state.cargando)
        assertEquals("Error de conexión", state.mensajeError)
        assertTrue(state.tickets.isEmpty())
    }

    @Test
    fun `crearTicket con campos vacios retorna error de validacion y no llama al repositorio`() = runTest {
        viewModel.crearTicket("", "Patio", "Descripción válida")

        val state = viewModel.uiState.value
        assertEquals("Por favor, completa todos los campos.", state.mensajeError)
        coVerify(exactly = 0) { ticketRepository.crearTicket(any()) }
    }

    @Test
    fun `crearTicket valido envia ticket con imagen y recarga lista`() = runTest {
        val ticketCreado = Ticket(
            id = 10,
            titulo = "Ventana rota",
            ubicacion = "Sala 2A",
            descripcion = "Vidrio trizado",
            imagenUri = "file:///foto.jpg"
        )
        coEvery { ticketRepository.crearTicket(any()) } returns Resultado.Exito(ticketCreado)
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(listOf(ticketCreado))

        var exitoEjecutado = false
        viewModel.crearTicket("Ventana rota", "Sala 2A", "Vidrio trizado", "file:///foto.jpg") {
            exitoEjecutado = true
        }

        assertTrue(exitoEjecutado)
        assertEquals(1, viewModel.uiState.value.tickets.size)
        coVerify(exactly = 1) { ticketRepository.crearTicket(any()) }
    }

    @Test
    fun `cambiarEstadoTicket actualiza estado y recarga tickets`() = runTest {
        val ticketResuelto = Ticket(1, "Luz quemada", "Pasillo", "Tubo fluorescente", estado = "Resuelto")
        coEvery { ticketRepository.cambiarEstadoTicket(1, "Resuelto") } returns Resultado.Exito(ticketResuelto)
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(listOf(ticketResuelto))

        viewModel.cambiarEstadoTicket(1, "Resuelto")

        assertEquals("Resuelto", viewModel.uiState.value.tickets.first().estado)
        coVerify(exactly = 1) { ticketRepository.cambiarEstadoTicket(1, "Resuelto") }
    }

    @Test
    fun `eliminarTicket borra el reporte y actualiza lista`() = runTest {
        coEvery { ticketRepository.eliminarTicket(1) } returns Resultado.Exito(Unit)
        coEvery { ticketRepository.obtenerTickets() } returns Resultado.Exito(emptyList())

        viewModel.eliminarTicket(1)

        assertTrue(viewModel.uiState.value.tickets.isEmpty())
        coVerify(exactly = 1) { ticketRepository.eliminarTicket(1) }
    }

    @Test
    fun `limpiarMensajes reinicia errores y mensajes de exito`() = runTest {
        viewModel.crearTicket("", "", "")
        assertNotNull(viewModel.uiState.value.mensajeError)

        viewModel.limpiarMensajes()
        assertNull(viewModel.uiState.value.mensajeError)
        assertNull(viewModel.uiState.value.mensajeExito)
    }
}