package com.example.eduffixx.viewmodel

import android.content.Context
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
    private val context: Context = mockk(relaxed = true)
    private lateinit var ticketRepository: TicketRepository
    private lateinit var viewModel: TicketViewModel

    private val ticketEjemplo = Ticket(
        1,
        "Ventana rota",
        "Sala 2A",
        "Vidrio quebrado",
        "Pendiente",
        creadoPor = "12.345.678-5"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        ticketRepository = mockk(relaxed = true)
        coEvery { ticketRepository.obtenerTicketsFlow(any()) } returns flowOf(listOf(ticketEjemplo))
        coEvery { ticketRepository.obtenerTicketsFlow(null) } returns flowOf(listOf(ticketEjemplo))
        viewModel = TicketViewModel(ticketRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `estado inicial no tiene errores por campo`() {
        assertTrue(viewModel.uiState.value.errores.isEmpty())
        assertTrue(viewModel.uiState.value.camposValidados.isEmpty())
    }

    @Test
    fun `configurarSesion observa tickets desde el repositorio`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "SOLICITANTE")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.tickets.size)
        assertEquals("Ventana rota", viewModel.uiState.value.tickets[0].titulo)
    }

    @Test
    fun `actualizarConexionYRefrescar cambia hayConexion e invoca sincronizacion`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "SOLICITANTE")
        viewModel.actualizarConexionYRefrescar(hayInternet = false)
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hayConexion)
        coVerify { ticketRepository.sincronizarConServidor(false, "12.345.678-5", "SOLICITANTE") }
    }

    @Test
    fun `crearTicket con campos vacios informa errores por campo`() = runTest {
        viewModel.crearTicket(context, "", "", "", null, hayInternet = true)

        val errores = viewModel.uiState.value.errores
        assertEquals("Ingresa un título.", errores["titulo"])
        assertEquals("Ingresa la ubicación.", errores["ubicacion"])
        assertEquals("Ingresa una descripción.", errores["descripcion"])
        assertNull(viewModel.uiState.value.mensajeError)
        coVerify(exactly = 0) { ticketRepository.crearTicket(any(), any(), any(), any()) }
    }

    @Test
    fun `crearTicket con titulo corto no llama al repositorio`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "SOLICITANTE")

        viewModel.crearTicket(
            context,
            "Si",
            "Patio",
            "Tiene una pata suelta",
            null,
            hayInternet = true
        )

        assertEquals(
            "El título debe tener al menos 3 caracteres.",
            viewModel.uiState.value.errores["titulo"]
        )
        coVerify(exactly = 0) { ticketRepository.crearTicket(any(), any(), any(), any()) }
    }

    @Test
    fun `crearTicket con descripcion corta no llama al repositorio`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "SOLICITANTE")

        viewModel.crearTicket(context, "Silla rota", "Patio", "Corta", null, hayInternet = true)

        assertEquals(
            "La descripción debe tener al menos 10 caracteres.",
            viewModel.uiState.value.errores["descripcion"]
        )
        coVerify(exactly = 0) { ticketRepository.crearTicket(any(), any(), any(), any()) }
    }

    @Test
    fun `crearTicket exitoso con conexion notifica exito y ejecuta callback`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "SOLICITANTE")
        coEvery { ticketRepository.crearTicket(any(), true, any(), any()) } returns
            Resultado.Exito(Unit)

        var exitoLlamado = false
        viewModel.crearTicket(
            context,
            "Silla rota",
            "Patio",
            "Tiene una pata suelta",
            null,
            hayInternet = true
        ) {
            exitoLlamado = true
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(exitoLlamado)
        assertEquals("Reporte enviado con éxito", viewModel.uiState.value.mensajeExito)
        assertTrue(viewModel.uiState.value.errores.isEmpty())
    }

    @Test
    fun `crearTicket sin conexion notifica guardado local`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "SOLICITANTE")
        coEvery { ticketRepository.crearTicket(any(), false, any(), any()) } returns
            Resultado.Exito(Unit)

        viewModel.crearTicket(
            context,
            "Silla rota",
            "Patio",
            "Tiene una pata suelta",
            null,
            hayInternet = false
        )
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.mensajeExito!!.contains("guardado localmente"))
    }

    @Test
    fun `cambiarEstadoTicket invoca al repositorio`() = runTest {
        viewModel.configurarSesion("12.345.678-5", "MANTENIMIENTO")
        viewModel.cambiarEstadoTicket(1, "Resuelto", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify {
            ticketRepository.cambiarEstadoTicket(
                1,
                "Resuelto",
                true,
                "12.345.678-5",
                "MANTENIMIENTO"
            )
        }
    }

    @Test
    fun `eliminarTicket borra el reporte y establece mensajeExito`() = runTest {
        viewModel.configurarSesion("admin@edufix", "ADMINISTRADOR")
        viewModel.eliminarTicket(1, hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Reporte eliminado", viewModel.uiState.value.mensajeExito)
        coVerify { ticketRepository.eliminarTicket(1, true, "admin@edufix", "ADMINISTRADOR") }
    }

    @Test
    fun `limpiarError quita solo el error del campo indicado`() = runTest {
        viewModel.crearTicket(context, "", "", "", null, hayInternet = true)
        assertNotNull(viewModel.uiState.value.errores["titulo"])
        assertNotNull(viewModel.uiState.value.errores["ubicacion"])
        assertTrue("titulo" in viewModel.uiState.value.camposValidados)

        viewModel.limpiarError("titulo")

        assertNull(viewModel.uiState.value.errores["titulo"])
        assertNotNull(viewModel.uiState.value.errores["ubicacion"])
        assertFalse("titulo" in viewModel.uiState.value.camposValidados)
    }

    @Test
    fun `limpiarMensajes borra mensajeError y mensajeExito`() {
        viewModel.crearTicket(context, "", "", "", null, hayInternet = true)
        viewModel.limpiarMensajes()

        assertNull(viewModel.uiState.value.mensajeError)
        assertNull(viewModel.uiState.value.mensajeExito)
    }
}
