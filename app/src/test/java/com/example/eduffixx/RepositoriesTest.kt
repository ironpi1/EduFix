package com.example.eduffixx

import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.remote.ClimaApiService
import com.example.eduffixx.data.remote.TicketApiService
import com.example.eduffixx.data.remote.UsuarioApiService
import com.example.eduffixx.data.remote.dto.*
import com.example.eduffixx.data.repository.ClimaRepository
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.TicketRepository
import com.example.eduffixx.data.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class RepositoriesTest {

    @Test
    fun `TicketRepository obtenerTickets retorna Exito cuando API responde 200`() = runTest {
        val api = mockk<TicketApiService>()
        val dto = TicketDto(1, "Puerta dañada", "Biblioteca", "Bisagra suelta", "Pendiente", null)
        coEvery { api.obtenerTickets() } returns Response.success(listOf(dto))

        val repo = TicketRepository(api)
        val resultado = repo.obtenerTickets()

        assertTrue(resultado is Resultado.Exito)
        assertEquals("Puerta dañada", (resultado as Resultado.Exito).datos[0].titulo)
    }

    @Test
    fun `TicketRepository crearTicket envia id null cuando ticket es nuevo y retorna Exito`() = runTest {
        val api = mockk<TicketApiService>()
        val nuevo = Ticket(id = 0, titulo = "Techo filtrado", ubicacion = "Gimnasio", descripcion = "Gotera")
        val dto = nuevo.toDto()
        assertNull(dto.id)

        coEvery { api.crearTicket(any()) } returns Response.success(dto.copy(id = 5))

        val repo = TicketRepository(api)
        val resultado = repo.crearTicket(nuevo)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(5, (resultado as Resultado.Exito).datos.id)
    }

    @Test
    fun `TicketRepository crearTicket retorna Error cuando API responde 500`() = runTest {
        val api = mockk<TicketApiService>()
        coEvery { api.crearTicket(any()) } returns Response.error(500, "Error interno".toResponseBody())

        val repo = TicketRepository(api)
        val resultado = repo.crearTicket(Ticket(titulo = "Test", ubicacion = "Patio", descripcion = "Desc"))

        assertTrue(resultado is Resultado.Error)
        assertEquals(500, (resultado as Resultado.Error).codigoHttp)
    }

    @Test
    fun `TicketRepository cambiarEstadoTicket y eliminarTicket funcionan correctamente`() = runTest {
        val api = mockk<TicketApiService>()
        val dtoActualizado = TicketDto(1, "Silla", "Sala 1", "Rota", "Resuelto", null)
        coEvery { api.cambiarEstadoTicket(1, EstadoTicketRequest("Resuelto")) } returns Response.success(dtoActualizado)
        coEvery { api.eliminarTicket(1) } returns Response.success(Unit)

        val repo = TicketRepository(api)
        val resEstado = repo.cambiarEstadoTicket(1, "Resuelto")
        val resEliminar = repo.eliminarTicket(1)

        assertTrue(resEstado is Resultado.Exito)
        assertEquals("Resuelto", (resEstado as Resultado.Exito).datos.estado)
        assertTrue(resEliminar is Resultado.Exito)
    }

    @Test
    fun `UsuarioRepository login y registrar retornan Exito con datos de dominio`() = runTest {
        val api = mockk<UsuarioApiService>()
        val usuario = Usuario("12.345.678-9", "Ana Gómez", "pass", "MANTENIMIENTO")
        val dto = usuario.toDto()
        coEvery { api.login(LoginRequest("12.345.678-9", "pass")) } returns Response.success(dto)
        coEvery { api.registrar(dto) } returns Response.success(dto)

        val repo = UsuarioRepository(api)
        val resLogin = repo.login("12.345.678-9", "pass")
        val resReg = repo.registrar(usuario)

        assertTrue(resLogin is Resultado.Exito)
        assertEquals("MANTENIMIENTO", (resLogin as Resultado.Exito).datos.rol)
        assertTrue(resReg is Resultado.Exito)
    }

    @Test
    fun `ClimaRepository obtenerClimaActual retorna temperatura de San Bernardo`() = runTest {
        val api = mockk<ClimaApiService>()
        val climaFake = ClimaResponse(CurrentWeatherDto(temperature = 25.0, windspeed = 10.5, weathercode = 1))
        coEvery { api.obtenerClimaSanBernardo(any(), any(), any()) } returns Response.success(climaFake)

        val repo = ClimaRepository(api)
        val resultado = repo.obtenerClimaActual()

        assertTrue(resultado is Resultado.Exito)
        assertEquals(25.0, (resultado as Resultado.Exito).datos.temperature, 0.01)
    }

    @Test
    fun `ClimaRepository maneja excepcion de red sin caer`() = runTest {
        val api = mockk<ClimaApiService>()
        coEvery { api.obtenerClimaSanBernardo(any(), any(), any()) } throws RuntimeException("Sin internet")

        val repo = ClimaRepository(api)
        val resultado = repo.obtenerClimaActual()

        assertTrue(resultado is Resultado.Error)
    }
}