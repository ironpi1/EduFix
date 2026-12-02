package com.example.eduffixx.data.repository

import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.remote.UsuarioApiService
import com.example.eduffixx.data.remote.dto.LoginRequest
import com.example.eduffixx.data.remote.dto.UsuarioDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class UsuarioRepositoryTest {

    private lateinit var apiService: UsuarioApiService
    private lateinit var repository: UsuarioRepository

    private val usuarioEjemplo = Usuario("12.345.678-9", "Juan Pérez", "123456", "SOLICITANTE")
    private val usuarioDtoEjemplo = UsuarioDto("12.345.678-9", "Juan Pérez", "123456", "SOLICITANTE")

    @Before
    fun setUp() {
        apiService = mockk()
        repository = UsuarioRepository(apiService)
    }

    @Test
    fun `login devuelve Exito cuando apiService responde correctamente`() = runTest {
        coEvery { apiService.login(LoginRequest("12.345.678-9", "123456")) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.login("12.345.678-9", "123456")

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
    }

    @Test
    fun `login devuelve Error cuando apiService devuelve error HTTP`() = runTest {
        coEvery { apiService.login(any()) } returns Response.error(401, "No autorizado".toResponseBody(null))

        val resultado = repository.login("12.345.678-9", "malamalita")

        assertTrue(resultado is Resultado.Error)
        assertEquals(401, (resultado as Resultado.Error).codigoHttp)
    }

    @Test
    fun `login devuelve Error cuando ocurre una excepcion de red`() = runTest {
        coEvery { apiService.login(any()) } throws Exception("Error de red")

        val resultado = repository.login("12.345.678-9", "123456")

        assertTrue(resultado is Resultado.Error)
        assertEquals("Error de red", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `registrar devuelve Exito cuando el usuario se crea`() = runTest {
        coEvery { apiService.registrar(any()) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.registrar(usuarioEjemplo)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
    }

    @Test
    fun `obtenerPorRut devuelve Exito con datos de usuario`() = runTest {
        coEvery { apiService.obtenerPorRut("12.345.678-9") } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.obtenerPorRut("12.345.678-9")

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
    }

    @Test
    fun `actualizarPerfil devuelve Exito al modificar datos`() = runTest {
        coEvery { apiService.actualizarPerfil(any(), any()) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.actualizarPerfil("12.345.678-9", usuarioEjemplo)

        assertTrue(resultado is Resultado.Exito)
    }

    @Test
    fun `eliminarPerfil devuelve Exito al borrar usuario`() = runTest {
        coEvery { apiService.eliminarPerfil("12.345.678-9") } returns Response.success(Unit)

        val resultado = repository.eliminarPerfil("12.345.678-9")

        assertTrue(resultado is Resultado.Exito)
    }
}
