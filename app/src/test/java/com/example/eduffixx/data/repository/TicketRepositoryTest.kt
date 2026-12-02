package com.example.eduffixx.data.repository

import com.example.eduffixx.data.local.dao.TicketLocalDao
import com.example.eduffixx.data.local.entity.TicketLocal
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.TicketApiService
import com.example.eduffixx.data.remote.dto.TicketDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class TicketRepositoryTest {

    private lateinit var ticketLocalDao: TicketLocalDao
    private lateinit var apiService: TicketApiService
    private lateinit var repository: TicketRepository

    private val ticketEjemplo = Ticket(1, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente")
    private val ticketLocalEjemplo = TicketLocal(1, 10, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente")
    private val ticketDtoEjemplo = TicketDto(10, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente")

    @Before
    fun setUp() {
        ticketLocalDao = mockk(relaxed = true)
        apiService = mockk()
        coEvery { ticketLocalDao.obtenerTodosFlow() } returns flowOf(listOf(ticketLocalEjemplo))
        coEvery { ticketLocalDao.insertar(any()) } returns 1L
        repository = TicketRepository(ticketLocalDao, apiService)
    }

    @Test
    fun `crearTicket guarda localmente en Room`() = runTest {
        val resultado = repository.crearTicket(ticketEjemplo, hayInternet = false)

        assertTrue(resultado is Resultado.Exito)
        coVerify { ticketLocalDao.insertar(any()) }
    }

    @Test
    fun `crearTicket con internet sincroniza con servidor`() = runTest {
        coEvery { apiService.crearTicket(any()) } returns Response.success(ticketDtoEjemplo)

        val resultado = repository.crearTicket(ticketEjemplo, hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        coVerify { apiService.crearTicket(any()) }
    }
}
