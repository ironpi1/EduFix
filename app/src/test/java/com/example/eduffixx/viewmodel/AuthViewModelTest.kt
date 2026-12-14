package com.example.eduffixx.viewmodel

import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var usuarioRepository: UsuarioRepository
    private lateinit var viewModel: AuthViewModel

    private val usuarioEjemplo = Usuario("12.345.678-9", "Juan Pérez", "123456", "SOLICITANTE")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        usuarioRepository = mockk(relaxed = true)
        viewModel = AuthViewModel(usuarioRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `estado inicial de AuthViewModel no tiene usuario logueado`() {
        val state = viewModel.uiState.value
        assertNull(state.usuarioLogueado)
        assertFalse(state.cargando)
        assertNull(state.mensajeError)
        assertNull(state.mensajeExito)
    }

    @Test
    fun `login con campos vacios establece mensajeError`() {
        viewModel.login("", "", hayInternet = true)

        assertEquals("Ingresa tu RUT y contraseña.", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `login exitoso actualiza usuarioLogueado y llama callback onExito`() = runTest {
        coEvery { usuarioRepository.login("12.345.678-9", "123456", true) } returns Resultado.Exito(usuarioEjemplo)

        var exitoLlamado = false
        viewModel.login("12.345.678-9", "123456", hayInternet = true) { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarioEjemplo, viewModel.uiState.value.usuarioLogueado)
        assertTrue(exitoLlamado)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `login con error de credenciales establece mensajeError`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Error("RUT o contraseña incorrectos")

        viewModel.login("12.345.678-9", "incorrecta", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("RUT o contraseña incorrectos", viewModel.uiState.value.mensajeError)
        assertNull(viewModel.uiState.value.usuarioLogueado)
    }

    @Test
    fun `registrar con campos vacios establece mensajeError`() {
        viewModel.registrar("", "", "", "", hayInternet = true)

        assertEquals("Por favor, completa todos los campos para registrarte.", viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `registrar exitoso asigna usuario y notifica exito`() = runTest {
        coEvery { usuarioRepository.registrar(any(), true) } returns Resultado.Exito(usuarioEjemplo)

        var exitoLlamado = false
        viewModel.registrar("Juan Pérez", "12.345.678-9", "123456", "SOLICITANTE", hayInternet = true) { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarioEjemplo, viewModel.uiState.value.usuarioLogueado)
        assertTrue(exitoLlamado)
    }

    @Test
    fun `actualizarPerfil exitoso modifica los datos del usuario logueado`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-9", "123456", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val usuarioActualizado = usuarioEjemplo.copy(nombre = "Juan Carlos")
        coEvery { usuarioRepository.actualizarPerfil("12.345.678-9", any()) } returns Resultado.Exito(usuarioActualizado)

        var exitoLlamado = false
        viewModel.actualizarPerfil("Juan Carlos", "123456") { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Juan Carlos", viewModel.uiState.value.usuarioLogueado?.nombre)
        assertTrue(exitoLlamado)
    }

    @Test
    fun `cerrarSesion limpia el usuario y resetea uiState`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-9", "123456", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.cerrarSesion()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.usuarioLogueado)
        coVerify { usuarioRepository.cerrarSesion() }
    }

    @Test
    fun `limpiarMensajes elimina mensajeError y mensajeExito`() {
        viewModel.login("", "", hayInternet = true)
        viewModel.limpiarMensajes()

        assertNull(viewModel.uiState.value.mensajeError)
        assertNull(viewModel.uiState.value.mensajeExito)
    }

    @Test
    fun `login con clave temporal marca cambio obligatorio y no navega`() = runTest {
        val usuarioTemporal = usuarioEjemplo.copy(debeCambiarContrasena = true)
        coEvery { usuarioRepository.login(any(), any(), true) } returns Resultado.Exito(usuarioTemporal)

        var exitoLlamado = false
        viewModel.login("12.345.678-9", "Temporal1", hayInternet = true) { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.debeCambiarContrasena)
        assertFalse(exitoLlamado)
        assertEquals(usuarioTemporal, viewModel.uiState.value.usuarioLogueado)
    }

    @Test
    fun `recuperarContrasena exitoso guarda la clave temporal en el estado`() = runTest {
        coEvery { usuarioRepository.recuperarContrasena("12.345.678-9", true) } returns
            Resultado.Exito("Abc123XyZ9")

        viewModel.recuperarContrasena("12.345.678-9", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Abc123XyZ9", viewModel.uiState.value.contrasenaTemporal)
        assertNull(viewModel.uiState.value.errorRecuperacion)
    }

    @Test
    fun `recuperarContrasena con RUT vacio no llama al repositorio`() = runTest {
        viewModel.recuperarContrasena("", hayInternet = true)

        assertEquals("Ingresa tu RUT.", viewModel.uiState.value.errorRecuperacion)
        coVerify(exactly = 0) { usuarioRepository.recuperarContrasena(any(), any()) }
    }

    @Test
    fun `recuperarContrasena con error guarda el mensaje`() = runTest {
        coEvery { usuarioRepository.recuperarContrasena(any(), any()) } returns
            Resultado.Error("No existe un usuario con ese RUT")

        viewModel.recuperarContrasena("no-existe", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("No existe un usuario con ese RUT", viewModel.uiState.value.errorRecuperacion)
        assertNull(viewModel.uiState.value.contrasenaTemporal)
    }

    @Test
    fun `cambiarContrasena exitoso limpia la bandera y llama callback`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns
            Resultado.Exito(usuarioEjemplo.copy(debeCambiarContrasena = true))
        viewModel.login("12.345.678-9", "123456", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val actualizado = usuarioEjemplo.copy(contrasena = "nuevaClave1", debeCambiarContrasena = false)
        coEvery {
            usuarioRepository.cambiarContrasena("12.345.678-9", "123456", "nuevaClave1", true)
        } returns Resultado.Exito(actualizado)

        var exitoLlamado = false
        viewModel.cambiarContrasena("123456", "nuevaClave1", "nuevaClave1", hayInternet = true) {
            exitoLlamado = true
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.debeCambiarContrasena)
        assertEquals("nuevaClave1", viewModel.uiState.value.usuarioLogueado?.contrasena)
        assertTrue(exitoLlamado)
    }

    @Test
    fun `cambiarContrasena con confirmacion distinta no llama al repositorio`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-9", "123456", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarContrasena("123456", "nuevaClave1", "otraClave1", hayInternet = true)

        assertEquals("Las contraseñas no coinciden.", viewModel.uiState.value.errorCambioContrasena)
        coVerify(exactly = 0) { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) }
    }

    @Test
    fun `cambiarContrasena con nueva clave corta no llama al repositorio`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-9", "123456", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarContrasena("123456", "corta", "corta", hayInternet = true)

        assertEquals(
            "La nueva contraseña debe tener al menos 8 caracteres.",
            viewModel.uiState.value.errorCambioContrasena
        )
        coVerify(exactly = 0) { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) }
    }

    @Test
    fun `cambiarContrasena con error del repositorio guarda el mensaje`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-9", "123456", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) } returns
            Resultado.Error("La contraseña actual no coincide")

        viewModel.cambiarContrasena("incorrecta", "nuevaClave1", "nuevaClave1", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("La contraseña actual no coincide", viewModel.uiState.value.errorCambioContrasena)
        assertFalse(viewModel.uiState.value.debeCambiarContrasena)
    }
}
