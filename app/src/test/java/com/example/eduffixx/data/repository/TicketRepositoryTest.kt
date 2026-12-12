package com.example.eduffixx.data.repository

import com.example.eduffixx.data.local.dao.TicketLocalDao
import com.example.eduffixx.data.local.entity.SyncEstado
import com.example.eduffixx.data.local.entity.TicketLocal
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.TicketApiService
import com.example.eduffixx.data.remote.dto.TicketDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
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
    private val ticketLocalEjemplo = TicketLocal(1, 10, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente", null, SyncEstado.SINCRONIZADO.name)
    private val ticketDtoEjemplo = TicketDto(10, "Silla rota", "Sala 4B", "Tiene una pata rota", "Pendiente")

    @Before
    fun setUp() {
        ticketLocalDao = mockk(relaxed = true)
        apiService = mockk(relaxed = true)
        coEvery { ticketLocalDao.obtenerTodosFlow() } returns flowOf(listOf(ticketLocalEjemplo))
        coEvery { ticketLocalDao.insertar(any()) } returns 1L
        repository = TicketRepository(ticketLocalDao, apiService)
    }

    @Test
    fun `obtenerTicketsFlow emite lista de tickets locales mapeados a dominio`() = runTest {
        val lista = repository.obtenerTicketsFlow().first()

        assertEquals(1, lista.size)
        assertEquals(10, lista[0].id)
        assertEquals("Silla rota", lista[0].titulo)
    }

    @Test
    fun `sincronizarConServidor sin conexion no llama al backend`() = runTest {
        repository.sincronizarConServidor(hayInternet = false, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        coVerify(exactly = 0) { apiService.obtenerTickets() }
    }

    @Test
    fun `sincronizarConServidor con conexion procesa pendientes y refresca Room`() = runTest {
        coEvery { ticketLocalDao.obtenerPendientes() } returns emptyList()
        coEvery { apiService.obtenerTickets() } returns Response.success(listOf(ticketDtoEjemplo))

        repository.sincronizarConServidor(hayInternet = true, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        coVerify { ticketLocalDao.borrarSincronizados() }
        coVerify { ticketLocalDao.insertarLista(any()) }
    }

    @Test
    fun `sincronizarConServidor cuando falla refresco mantiene datos locales en Room`() = runTest {
        coEvery { ticketLocalDao.obtenerPendientes() } returns emptyList()
        coEvery { apiService.obtenerTickets() } throws Exception("Fallo de red")

        repository.sincronizarConServidor(hayInternet = true, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        coVerify(exactly = 0) { ticketLocalDao.borrarSincronizados() }
    }

    @Test
    fun `crearTicket sin conexion guarda en Room como PENDIENTE_CREAR`() = runTest {
        val resultado = repository.crearTicket(ticketEjemplo, hayInternet = false, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        assertTrue(resultado is Resultado.Exito)
        coVerify {
            ticketLocalDao.insertar(match {
                it.syncEstado == SyncEstado.PENDIENTE_CREAR.name
            })
        }
        coVerify(exactly = 0) { apiService.crearTicket(any(), any(), any()) }
    }

    @Test
    fun `crearTicket con conexion guarda en Room y actualiza a SINCRONIZADO`() = runTest {
        coEvery { apiService.crearTicket(any(), any(), any()) } returns Response.success(ticketDtoEjemplo)

        val resultado = repository.crearTicket(ticketEjemplo, hayInternet = true, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        assertTrue(resultado is Resultado.Exito)
        coVerify { apiService.crearTicket(any(), any(), any()) }
        coVerify {
            ticketLocalDao.actualizar(match {
                it.remoteId == 10 && it.syncEstado == SyncEstado.SINCRONIZADO.name
            })
        }
    }

    @Test
    fun `crearTicket con conexion pero fallo de red queda como PENDIENTE_CREAR`() = runTest {
        coEvery { apiService.crearTicket(any(), any(), any()) } throws Exception("Sin red")

        val resultado = repository.crearTicket(ticketEjemplo, hayInternet = true, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        assertTrue(resultado is Resultado.Exito)
        coVerify {
            ticketLocalDao.actualizar(match {
                it.syncEstado == SyncEstado.PENDIENTE_CREAR.name
            })
        }
    }

    @Test
    fun `crearTicket con conexion pero error HTTP queda como PENDIENTE_CREAR`() = runTest {
        coEvery { apiService.crearTicket(any(), any(), any()) } returns Response.error(500, "Error".toResponseBody(null))

        val resultado = repository.crearTicket(ticketEjemplo, hayInternet = true, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        assertTrue(resultado is Resultado.Exito)
        coVerify {
            ticketLocalDao.actualizar(match {
                it.syncEstado == SyncEstado.PENDIENTE_CREAR.name
            })
        }
    }

    @Test
    fun `cambiarEstadoTicket sin conexion sobre ticket sincronizado cambia a PENDIENTE_ACTUALIZAR`() = runTest {
        coEvery { ticketLocalDao.obtenerPorRemoteId(10) } returns ticketLocalEjemplo

        repository.cambiarEstadoTicket(10, "Resuelto", hayInternet = false, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        coVerify {
            ticketLocalDao.actualizar(match {
                it.estado == "Resuelto" && it.syncEstado == SyncEstado.PENDIENTE_ACTUALIZAR.name
            })
        }
    }

    @Test
    fun `cambiarEstadoTicket con conexion actualiza backend y queda SINCRONIZADO`() = runTest {
        coEvery { ticketLocalDao.obtenerPorRemoteId(10) } returns ticketLocalEjemplo
        coEvery { apiService.cambiarEstadoTicket(eq(10), any(), any(), any()) } returns Response.success(ticketDtoEjemplo.copy(estado = "Resuelto"))

        repository.cambiarEstadoTicket(10, "Resuelto", hayInternet = true, rutUsuario = "mant", rolUsuario = "MANTENIMIENTO")

        coVerify { apiService.cambiarEstadoTicket(eq(10), any(), any(), any()) }
        coVerify {
            ticketLocalDao.actualizar(match {
                it.estado == "Resuelto" && it.syncEstado == SyncEstado.SINCRONIZADO.name
            })
        }
    }

    @Test
    fun `eliminarTicket creado offline sin remoteId borra inmediatamente solo en Room`() = runTest {
        val ticketPendienteCrear = ticketLocalEjemplo.copy(remoteId = null, syncEstado = SyncEstado.PENDIENTE_CREAR.name)
        coEvery { ticketLocalDao.obtenerPorRemoteId(1) } returns null
        coEvery { ticketLocalDao.obtenerPorLocalId(1) } returns ticketPendienteCrear

        repository.eliminarTicket(1, hayInternet = false, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        coVerify { ticketLocalDao.borrarPorLocalId(1) }
        coVerify(exactly = 0) { apiService.eliminarTicket(any(), any(), any()) }
    }

    @Test
    fun `eliminarTicket con conexion y remoteId elimina en backend y borra de Room`() = runTest {
        coEvery { ticketLocalDao.obtenerPorRemoteId(10) } returns ticketLocalEjemplo
        coEvery { apiService.eliminarTicket(10, any(), any()) } returns Response.success(Unit)

        repository.eliminarTicket(10, hayInternet = true, rutUsuario = "admin", rolUsuario = "ADMINISTRADOR")

        coVerify { apiService.eliminarTicket(10, any(), any()) }
        coVerify { ticketLocalDao.borrarPorLocalId(1) }
    }

    @Test
    fun `eliminarTicket sin conexion marca como PENDIENTE_ELIMINAR`() = runTest {
        coEvery { ticketLocalDao.obtenerPorRemoteId(10) } returns ticketLocalEjemplo

        repository.eliminarTicket(10, hayInternet = false, rutUsuario = "admin", rolUsuario = "ADMINISTRADOR")

        coVerify {
            ticketLocalDao.actualizar(match {
                it.syncEstado == SyncEstado.PENDIENTE_ELIMINAR.name
            })
        }
    }

    @Test
    fun `sincronizarPendientes procesa PENDIENTE_CREAR, PENDIENTE_ACTUALIZAR y PENDIENTE_ELIMINAR`() = runTest {
        val pendienteCrear = TicketLocal(1, null, "Nuevo", "Sala 1", "Desc", "Pendiente", null, "1-1", SyncEstado.PENDIENTE_CREAR.name)
        val pendienteActualizar = TicketLocal(2, 20, "Edit", "Sala 2", "Desc", "Resuelto", null, "1-1", SyncEstado.PENDIENTE_ACTUALIZAR.name)
        val pendienteEliminar = TicketLocal(3, 30, "Borrar", "Sala 3", "Desc", "Pendiente", null, "1-1", SyncEstado.PENDIENTE_ELIMINAR.name)

        coEvery { ticketLocalDao.obtenerPendientes() } returns listOf(pendienteCrear, pendienteActualizar, pendienteEliminar)
        coEvery { apiService.crearTicket(any(), any(), any()) } returns Response.success(TicketDto(100, "Nuevo", "Sala 1", "Desc", "Pendiente"))
        coEvery { apiService.cambiarEstadoTicket(eq(20), any(), any(), any()) } returns Response.success(TicketDto(20, "Edit", "Sala 2", "Desc", "Resuelto"))
        coEvery { apiService.eliminarTicket(30, any(), any()) } returns Response.success(Unit)

        repository.sincronizarConServidor(hayInternet = true, rutUsuario = "1-1", rolUsuario = "SOLICITANTE")

        coVerify { apiService.crearTicket(any(), any(), any()) }
        coVerify { apiService.cambiarEstadoTicket(eq(20), any(), any(), any()) }
        coVerify { apiService.eliminarTicket(30, any(), any()) }
        coVerify { ticketLocalDao.borrarPorLocalId(3) }
    }
}
