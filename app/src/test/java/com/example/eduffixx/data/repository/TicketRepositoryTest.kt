package com.example.eduffixx.data.repository

import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.TicketApiService
import com.example.eduffixx.data.remote.dto.TicketDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class TicketRepositoryTest {

    private lateinit var apiService: TicketApiService
    private lateinit var repository: TicketRepository

    private val ticketEjemplo = Ticket(1, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente")
    private val ticketDtoEjemplo = TicketDto(1, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente")

    @Before
    fun setUp() {
        apiService = mockk()
        repository = TicketRepository(apiService)
    }

    @Test
    fun `obtenerTickets devuelve lista de tickets exitosamente`() = runTest {
        coEvery { apiService.obtenerTickets() } returns Response.success(listOf(ticketDtoEjemplo))

        val resultado = repository.obtenerTickets()

        assertTrue(resultado is Resultado.Exito)
        assertEquals(1, (resultado as Resultado.Exito).datos.size)
        assertEquals("Silla rota", resultado.datos[0].titulo)
    }

    @Test
    fun `obtenerTickets devuelve Error cuando el servidor falla`() = runTest {
        coEvery { apiService.obtenerTickets() } returns Response.error(500, "Error interno".toResponseBody(null))

        val resultado = repository.obtenerTickets()

        assertTrue(resultado is Resultado.Error)
        assertEquals(500, (resultado as Resultado.Error).codigoHttp)
    }

    @Test
    fun `crearTicket devuelve Exito con el ticket creado`() = runTest {
        coEvery { apiService.crearTicket(any()) } returns Response.success(ticketDtoEjemplo)

        val resultado = repository.crearTicket(ticketEjemplo)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(1, (resultado as Resultado.Exito).datos.id)
    }

    @Test
    fun `cambiarEstadoTicket actualiza estado a Resuelto`() = runTest {
        val ticketResueltoDto = ticketDtoEjemplo.copy(estado = "Resuelto")
        coEvery { apiService.cambiarEstadoTicket(1, any()) } returns Response.success(ticketResueltoDto)

        val resultado = repository.cambiarEstadoTicket(1, "Resuelto")

        assertTrue(resultado is Resultado.Exito)
        assertEquals("Resuelto", (resultado as Resultado.Exito).datos.estado)
    }

    @Test
    fun `eliminarTicket borra el reporte correctamente`() = runTest {
        coEvery { apiService.eliminarTicket(1) } returns Response.success(Unit)

        val resultado = repository.eliminarTicket(1)

        assertTrue(resultado is Resultado.Exito)
    }
}
