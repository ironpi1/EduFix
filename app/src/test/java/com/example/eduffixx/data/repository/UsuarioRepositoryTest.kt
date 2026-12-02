package com.example.eduffixx.data.repository

import com.example.eduffixx.data.local.dao.UsuarioLocalDao
import com.example.eduffixx.data.local.entity.UsuarioLocal
import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.remote.UsuarioApiService
import com.example.eduffixx.data.remote.dto.LoginRequest
import com.example.eduffixx.data.remote.dto.UsuarioDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
        apiService = mockk()
        repository = UsuarioRepository(usuarioLocalDao, apiService)
    }

    @Test
    fun `login con internet devuelve Exito y guarda cache`() = runTest {
        coEvery { apiService.login(LoginRequest("12.345.678-9", "123456")) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.login("12.345.678-9", "123456", hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
        coVerify { usuarioLocalDao.guardarUsuario(any()) }
    }

    @Test
    fun `login sin internet busca en cache local de Room`() = runTest {
        coEvery { usuarioLocalDao.buscarPorRutYContrasena("12.345.678-9", "123456") } returns usuarioLocalEjemplo

        val resultado = repository.login("12.345.678-9", "123456", hayInternet = false)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
    }

    @Test
    fun `registrar sin internet devuelve Error`() = runTest {
        val resultado = repository.registrar(usuarioEjemplo, hayInternet = false)

        assertTrue(resultado is Resultado.Error)
        assertEquals("Se requiere conexión a Internet para registrar una nueva cuenta.", (resultado as Resultado.Error).mensaje)
    }

    @Test
    fun `registrar con internet devuelve Exito`() = runTest {
        coEvery { apiService.registrar(any()) } returns Response.success(usuarioDtoEjemplo)

        val resultado = repository.registrar(usuarioEjemplo, hayInternet = true)

        assertTrue(resultado is Resultado.Exito)
        assertEquals(usuarioEjemplo, (resultado as Resultado.Exito).datos)
    }
}
