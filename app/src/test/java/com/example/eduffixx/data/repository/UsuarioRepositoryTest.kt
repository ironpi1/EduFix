package com.example.eduffixx.data.repository

import com.example.eduffixx.data.local.dao.UsuarioLocalDao
import com.example.eduffixx.data.local.entity.UsuarioLocal
import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.remote.UsuarioApiService
import com.example.eduffixx.data.remote.dto.CambiarContrasenaRequest
import com.example.eduffixx.data.remote.dto.LoginRequest
import com.example.eduffixx.data.remote.dto.RecuperarContrasenaRequest
import com.example.eduffixx.data.remote.dto.RecuperarContrasenaResponse
import com.example.eduffixx.data.remote.dto.UsuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class UsuarioRepositoryTest {

    private lateinit var usuarioLocalDao: UsuarioLocalDao
    private lateinit var apiService: UsuarioApiService
    private lateinit var repository: UsuarioRepository

    private val usuarioEjemplo = Usuario("12.345.678-9", "Juan Pérez", "123456", "SOLICITANTE")
    private val usuarioDtoEjemplo = UsuarioDto("12.345.678-9", "Juan Pérez", "123456", "SOLICITANTE")
    private val usuarioLocalEjemplo = UsuarioLocal("12.345.678-9", "Juan Pérez", "123456", "SOLICITANTE", true)

    @Before
    fun setUp() {
        usuarioLocalDao = mockk(relaxed = true)
        apiService = mockk(relaxed = true)
        repository = UsuarioRepository(usuarioLocalDao, apiService)
    }

    @Test
    fun `login con internet devuelve Exito y guarda cache local`() = runTest {
        coEvery { apiService.login(LoginRequest("12.345.678-9", "123456")) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.login("12.345.678-9", "123456", hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
        coVerify { usuarioLocalDao.cerrarTodasLasSesiones() }
        coVerify { usuarioLocalDao.guardarUsuario(any()) }
    }

    @Test
    fun `login con internet y falla de red realiza fallback a cache de Room`() = runTest {
        coEvery { apiService.login(any()) } throws Exception("Sin red")
        coEvery { usuarioLocalDao.buscarPorRutYContrasena("12.345.678-9", "123456") } returns usuarioLocalEjemplo

        val resultado = repository.login("12.345.678-9", "123456", hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
    }

    @Test
    fun `login sin internet usa cache local existente`() = runTest {
        coEvery { usuarioLocalDao.buscarPorRutYContrasena("12.345.678-9", "123456") } returns usuarioLocalEjemplo

        val resultado = repository.login("12.345.678-9", "123456", hayInternet = false)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
        coVerify { usuarioLocalDao.activarSesion("12.345.678-9") }
    }

    @Test
    fun `login sin internet sin cache previo devuelve Error explicativo`() = runTest {
        coEvery { usuarioLocalDao.buscarPorRutYContrasena(any(), any()) } returns null

        val resultado = repository.login("12.345.678-9", "123456", hayInternet = false)

        assertTrue(resultado is Resultado.Error)
        assertTrue((resultado as Resultado.Error).mensaje.contains("Solo usuarios que hayan iniciado sesión previamente"))
    }

    @Test
    fun `login con internet credenciales invalidas devuelve Error`() = runTest {
        coEvery { apiService.login(any()) } returns Response.error(401, "No autorizado".toResponseBody(null))
        coEvery { usuarioLocalDao.buscarPorRutYContrasena(any(), any()) } returns null

        val resultado = repository.login("12.345.678-9", "malamalita", hayInternet = true)

        assertTrue(resultado is Resultado.Error)
        assertEquals("RUT o contraseña incorrectos", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `registrar sin internet devuelve Error`() = runTest {
        val resultado = repository.registrar(usuarioEjemplo, hayInternet = false)

        assertTrue(resultado is Resultado.Error)
        assertEquals("Se requiere conexión a Internet para registrar una nueva cuenta.", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `registrar con internet exitoso guarda usuario en Room`() = runTest {
        coEvery { apiService.registrar(any()) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.registrar(usuarioEjemplo, hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
        coVerify { usuarioLocalDao.guardarUsuario(any()) }
    }

    @Test
    fun `registrar con internet pero error HTTP devuelve Error`() = runTest {
        coEvery { apiService.registrar(any()) } returns Response.error(400, "Error".toResponseBody(null))

        val resultado = repository.registrar(usuarioEjemplo, hayInternet = true)

        assertTrue(resultado is Resultado.Error)
        assertEquals("Error al registrar usuario (400)", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `actualizarPerfil modifica datos y guarda en cache`() = runTest {
        coEvery { apiService.actualizarPerfil("12.345.678-9", any()) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.actualizarPerfil("12.345.678-9", usuarioEjemplo)

        assertTrue(resultado is Resultado.Exito)
        coVerify { usuarioLocalDao.guardarUsuario(any()) }
    }

    @Test
    fun `obtenerSesionGuardada devuelve el usuario con sesion activa`() = runTest {
        coEvery { usuarioLocalDao.obtenerSesionActiva() } returns usuarioLocalEjemplo

        val usuario = repository.obtenerSesionGuardada()

        assertEquals(usuarioEjemplo, usuario)
    }

    @Test
    fun `cerrarSesion limpia todas las sesiones en Room`() = runTest {
        repository.cerrarSesion()

        coVerify { usuarioLocalDao.cerrarTodasLasSesiones() }
    }

    @Test
    fun `recuperarContrasena sin internet devuelve Error`() = runTest {
        val resultado = repository.recuperarContrasena("12.345.678-9", hayInternet = false)

        assertTrue(resultado is Resultado.Error)
        assertEquals(
            "Requiere conexión a Internet para recuperar la contraseña.",
            (resultado as Resultado.Error).mensaje
        )
    }

    @Test
    fun `recuperarContrasena exitosa devuelve la clave temporal`() = runTest {
        coEvery { apiService.recuperarContrasena(RecuperarContrasenaRequest("12.345.678-9")) } returns
            Response.success(RecuperarContrasenaResponse("Abc123XyZ9"))

        val resultado = repository.recuperarContrasena("12.345.678-9", hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        assertEquals("Abc123XyZ9", (resultado as Resultado.Exito).datos)
    }

    @Test
    fun `recuperarContrasena con RUT inexistente devuelve Error 404`() = runTest {
        coEvery { apiService.recuperarContrasena(any()) } returns
            Response.error(404, "No existe".toResponseBody(null))

        val resultado = repository.recuperarContrasena("no-existe", hayInternet = true)

        assertTrue(resultado is Resultado.Error)
        assertEquals("No existe un usuario con ese RUT", (resultado as Resultado.Error).mensaje)
        assertEquals(404, resultado.codigoHttp)
    }

    @Test
    fun `cambiarContrasena sin internet devuelve Error`() = runTest {
        val resultado = repository.cambiarContrasena(
            "12.345.678-9", "123456", "nuevaClave1", hayInternet = false
        )

        assertTrue(resultado is Resultado.Error)
        assertEquals(
            "Requiere conexión a Internet para cambiar la contraseña.",
            (resultado as Resultado.Error).mensaje
        )
    }

    @Test
    fun `cambiarContrasena exitoso guarda la nueva clave en cache`() = runTest {
        coEvery {
            apiService.cambiarContrasena(
                "12.345.678-9",
                CambiarContrasenaRequest("123456", "nuevaClave1")
            )
        } returns Response.success(usuarioDtoEjemplo.copy(contrasena = "", debeCambiarContrasena = false))

        val resultado = repository.cambiarContrasena(
            "12.345.678-9", "123456", "nuevaClave1", hayInternet = true
        )

        assertTrue(resultado is Resultado.Exito)
        val datos = (resultado as Resultado.Exito).datos
        assertEquals("nuevaClave1", datos.contrasena)
        assertFalse(datos.debeCambiarContrasena)
        coVerify { usuarioLocalDao.guardarUsuario(match { it.contrasena == "nuevaClave1" }) }
    }

    @Test
    fun `cambiarContrasena con clave actual incorrecta devuelve Error 401`() = runTest {
        coEvery { apiService.cambiarContrasena(any(), any()) } returns
            Response.error(401, "No autorizado".toResponseBody(null))

        val resultado = repository.cambiarContrasena(
            "12.345.678-9", "incorrecta", "nuevaClave1", hayInternet = true
        )

        assertTrue(resultado is Resultado.Error)
        assertEquals("La contraseña actual no coincide", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `cambiarContrasena con nueva clave corta devuelve Error 400`() = runTest {
        coEvery { apiService.cambiarContrasena(any(), any()) } returns
            Response.error(400, "Clave corta".toResponseBody(null))

        val resultado = repository.cambiarContrasena(
            "12.345.678-9", "123456", "corta", hayInternet = true
        )

        assertTrue(resultado is Resultado.Error)
        assertEquals(
            "La nueva contraseña debe tener al menos 8 caracteres",
            (resultado as Resultado.Error).mensaje
        )
    }
}
