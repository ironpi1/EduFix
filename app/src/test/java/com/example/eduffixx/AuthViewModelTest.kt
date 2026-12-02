package com.example.eduffixx

import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.UsuarioRepository
import com.example.eduffixx.viewmodel.AuthViewModel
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
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var usuarioRepository: UsuarioRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        usuarioRepository = mockk()
        viewModel = AuthViewModel(usuarioRepository)
    }

    @Test
    fun `login exitoso guarda usuarioLogueado y ejecuta callback`() = runTest {
        val usuario = Usuario("12.345.678-9", "Juan Pérez", "1234", "SOLICITANTE")
        coEvery { usuarioRepository.login("12.345.678-9", "1234") } returns Resultado.Exito(usuario)

        var navegacionEjecutada = false
        viewModel.login("12.345.678-9", "1234") {
            navegacionEjecutada = true
        }

        val state = viewModel.uiState.value
        assertTrue(navegacionEjecutada)
        assertEquals("Juan Pérez", state.usuarioLogueado?.nombre)
        assertEquals("SOLICITANTE", state.usuarioLogueado?.rol)
        assertNull(state.mensajeError)
    }

    @Test
    fun `login con campos vacios muestra error y no llama API`() = runTest {
        viewModel.login("", "")

        assertEquals("Ingresa tu RUT y contraseña.", viewModel.uiState.value.mensajeError)
        coVerify(exactly = 0) { usuarioRepository.login(any(), any()) }
    }

    @Test
    fun `login fallido muestra mensaje de error`() = runTest {
        coEvery { usuarioRepository.login(any(), any()) } returns Resultado.Error("Credenciales inválidas", 401)

        viewModel.login("11.111.111-1", "malaclave")

        assertNull(viewModel.uiState.value.usuarioLogueado)
        assertEquals("Credenciales inválidas", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `registrar crea cuenta de mantenimiento correctamente`() = runTest {
        val nuevo = Usuario("98.765.432-1", "Carlos Soto", "admin123", "MANTENIMIENTO")
        coEvery { usuarioRepository.registrar(nuevo) } returns Resultado.Exito(nuevo)

        var registrado = false
        viewModel.registrar("Carlos Soto", "98.765.432-1", "admin123", "MANTENIMIENTO") {
            registrado = true
        }

        assertTrue(registrado)
        assertEquals("MANTENIMIENTO", viewModel.uiState.value.usuarioLogueado?.rol)
    }

    @Test
    fun `registrar con campos vacios retorna error de validacion`() = runTest {
        viewModel.registrar("", "12.345.678-9", "1234", "SOLICITANTE")

        assertEquals("Por favor, completa todos los campos para registrarte.", viewModel.uiState.value.mensajeError)
        coVerify(exactly = 0) { usuarioRepository.registrar(any()) }
    }

    @Test
    fun `actualizarPerfil modifica nombre del usuario logueado`() = runTest {
        val inicial = Usuario("12.345.678-9", "Juan", "1234", "SOLICITANTE")
        val actualizado = inicial.copy(nombre = "Juan Actualizado")
        coEvery { usuarioRepository.login("12.345.678-9", "1234") } returns Resultado.Exito(inicial)
        coEvery { usuarioRepository.actualizarPerfil("12.345.678-9", actualizado) } returns Resultado.Exito(actualizado)

        viewModel.login("12.345.678-9", "1234")
        viewModel.actualizarPerfil("Juan Actualizado", "1234")

        assertEquals("Juan Actualizado", viewModel.uiState.value.usuarioLogueado?.nombre)
    }

    @Test
    fun `cerrarSesion limpia el estado del usuario`() = runTest {
        val usuario = Usuario("12.345.678-9", "Juan", "1234", "SOLICITANTE")
        coEvery { usuarioRepository.login(any(), any()) } returns Resultado.Exito(usuario)

        viewModel.login("12.345.678-9", "1234")
        viewModel.cerrarSesion()

        assertNull(viewModel.uiState.value.usuarioLogueado)
    }
}