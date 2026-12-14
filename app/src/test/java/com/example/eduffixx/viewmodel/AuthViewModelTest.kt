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

    private val usuarioEjemplo = Usuario("12.345.678-5", "Juan Pérez", "Clave123", "SOLICITANTE")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        usuarioRepository = mockk(relaxed = true)
        coEvery { usuarioRepository.obtenerSesionGuardada() } returns null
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
        assertTrue(state.errores.isEmpty())
        assertTrue(state.camposValidados.isEmpty())
    }

    @Test
    fun `inicializacion restaura la sesion guardada si existe`() = runTest {
        val repo: UsuarioRepository = mockk(relaxed = true)
        coEvery { repo.obtenerSesionGuardada() } returns usuarioEjemplo
        val vm = AuthViewModel(repo)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarioEjemplo, vm.uiState.value.usuarioLogueado)
        assertFalse(vm.uiState.value.verificandoSesion)
    }

    @Test
    fun `login con campos vacios informa errores por campo`() {
        viewModel.login("", "", hayInternet = true)

        val errores = viewModel.uiState.value.errores
        assertEquals("Ingresa tu RUT o identificador.", errores["rut"])
        assertEquals("Ingresa tu contraseña.", errores["contrasena"])
        assertNull(viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `login con RUT invalido no llama al repositorio`() = runTest {
        viewModel.login("12.345.678-9", "Clave123", hayInternet = true)

        assertEquals(
            "El dígito verificador no es correcto.",
            viewModel.uiState.value.errores["rut"]
        )
        coVerify(exactly = 0) { usuarioRepository.login(any(), any(), any()) }
    }

    @Test
    fun `login acepta identificador con arroba`() = runTest {
        coEvery {
            usuarioRepository.login("admin@edufix", "Admin123", true)
        } returns Resultado.Exito(usuarioEjemplo)

        viewModel.login("admin@edufix", "Admin123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarioEjemplo, viewModel.uiState.value.usuarioLogueado)
        assertTrue(viewModel.uiState.value.errores.isEmpty())
    }

    @Test
    fun `login exitoso actualiza usuarioLogueado y llama callback onExito`() = runTest {
        coEvery {
            usuarioRepository.login("12.345.678-5", "Clave123", true)
        } returns Resultado.Exito(usuarioEjemplo)

        var exitoLlamado = false
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true) { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarioEjemplo, viewModel.uiState.value.usuarioLogueado)
        assertTrue(exitoLlamado)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `login con error de credenciales establece mensajeError`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns
            Resultado.Error("RUT o contraseña incorrectos")

        viewModel.login("12.345.678-5", "incorrecta", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("RUT o contraseña incorrectos", viewModel.uiState.value.mensajeError)
        assertNull(viewModel.uiState.value.usuarioLogueado)
    }

    @Test
    fun `registrar con campos vacios informa errores por campo`() {
        viewModel.registrar("", "", "", "", hayInternet = true)

        val errores = viewModel.uiState.value.errores
        assertEquals("Ingresa tu nombre.", errores["nombre"])
        assertEquals("Ingresa tu RUT.", errores["rut"])
        assertEquals("Ingresa una contraseña.", errores["contrasena"])
        assertNull(viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `registrar con RUT invalido no llama al repositorio`() = runTest {
        viewModel.registrar(
            "Juan Pérez",
            "12.345.678-9",
            "Clave123",
            "SOLICITANTE",
            hayInternet = true
        )

        assertEquals(
            "El dígito verificador no es correcto.",
            viewModel.uiState.value.errores["rut"]
        )
        coVerify(exactly = 0) { usuarioRepository.registrar(any(), any()) }
    }

    @Test
    fun `registrar con contrasena debil no llama al repositorio`() = runTest {
        viewModel.registrar("Juan Pérez", "12.345.678-5", "12345678", "SOLICITANTE", hayInternet = true)

        assertEquals(
            "La contraseña debe incluir al menos una letra.",
            viewModel.uiState.value.errores["contrasena"]
        )
        coVerify(exactly = 0) { usuarioRepository.registrar(any(), any()) }
    }

    @Test
    fun `registrar exitoso asigna usuario y notifica exito`() = runTest {
        coEvery { usuarioRepository.registrar(any(), true) } returns
            Resultado.Exito(usuarioEjemplo)

        var exitoLlamado = false
        viewModel.registrar(
            "Juan Pérez",
            "12.345.678-5",
            "Clave123",
            "SOLICITANTE",
            hayInternet = true
        ) { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarioEjemplo, viewModel.uiState.value.usuarioLogueado)
        assertTrue(exitoLlamado)
    }

    @Test
    fun `actualizarPerfil exitoso modifica los datos del usuario logueado`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val usuarioActualizado = usuarioEjemplo.copy(
            nombre = "Juan Carlos",
            contrasena = "nuevaClave1"
        )
        coEvery { usuarioRepository.actualizarPerfil("12.345.678-5", any()) } returns
            Resultado.Exito(usuarioActualizado)

        var exitoLlamado = false
        viewModel.actualizarPerfil("Juan Carlos", "nuevaClave1", "nuevaClave1") {
            exitoLlamado = true
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Juan Carlos", viewModel.uiState.value.usuarioLogueado?.nombre)
        assertTrue(exitoLlamado)
    }

    @Test
    fun `actualizarPerfil con nombre corto no llama al repositorio`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.actualizarPerfil("Ju", "")

        assertEquals(
            "El nombre debe tener al menos 3 caracteres.",
            viewModel.uiState.value.errores["nombre"]
        )
        coVerify(exactly = 0) { usuarioRepository.actualizarPerfil(any(), any()) }
    }

    @Test
    fun `actualizarPerfil con confirmacion distinta no llama al repositorio`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.actualizarPerfil("Juan Carlos", "nuevaClave1", "otraClave1")

        assertEquals(
            "Las contraseñas no coinciden.",
            viewModel.uiState.value.errores["confirmacion"]
        )
        coVerify(exactly = 0) { usuarioRepository.actualizarPerfil(any(), any()) }
    }

    @Test
    fun `cerrarSesion limpia el usuario y resetea uiState`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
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
    fun `limpiarError quita solo el error del campo indicado`() {
        viewModel.login("", "", hayInternet = true)
        assertNotNull(viewModel.uiState.value.errores["rut"])
        assertNotNull(viewModel.uiState.value.errores["contrasena"])
        assertTrue("rut" in viewModel.uiState.value.camposValidados)

        viewModel.limpiarError("rut")

        assertNull(viewModel.uiState.value.errores["rut"])
        assertNotNull(viewModel.uiState.value.errores["contrasena"])
        assertFalse("rut" in viewModel.uiState.value.camposValidados)
    }

    @Test
    fun `login con clave temporal marca cambio obligatorio y no navega`() = runTest {
        val usuarioTemporal = usuarioEjemplo.copy(debeCambiarContrasena = true)
        coEvery { usuarioRepository.login(any(), any(), true) } returns
            Resultado.Exito(usuarioTemporal)

        var exitoLlamado = false
        viewModel.login("12.345.678-5", "Temporal1", hayInternet = true) { exitoLlamado = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.debeCambiarContrasena)
        assertFalse(exitoLlamado)
        assertEquals(usuarioTemporal, viewModel.uiState.value.usuarioLogueado)
    }

    @Test
    fun `recuperarContrasena exitoso guarda la clave temporal en el estado`() = runTest {
        coEvery { usuarioRepository.recuperarContrasena("12.345.678-5", true) } returns
            Resultado.Exito("Abc123XyZ9")

        viewModel.recuperarContrasena("12.345.678-5", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Abc123XyZ9", viewModel.uiState.value.contrasenaTemporal)
        assertNull(viewModel.uiState.value.errorRecuperacion)
        assertTrue(viewModel.uiState.value.errores.isEmpty())
    }

    @Test
    fun `recuperarContrasena con RUT vacio no llama al repositorio`() = runTest {
        viewModel.recuperarContrasena("", hayInternet = true)

        assertEquals(
            "Ingresa tu RUT o identificador.",
            viewModel.uiState.value.errores["rut"]
        )
        assertNull(viewModel.uiState.value.errorRecuperacion)
        coVerify(exactly = 0) { usuarioRepository.recuperarContrasena(any(), any()) }
    }

    @Test
    fun `recuperarContrasena con error guarda el mensaje`() = runTest {
        coEvery { usuarioRepository.recuperarContrasena(any(), any()) } returns
            Resultado.Error("No existe un usuario con ese RUT")

        viewModel.recuperarContrasena("12.345.678-5", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("No existe un usuario con ese RUT", viewModel.uiState.value.errorRecuperacion)
        assertNull(viewModel.uiState.value.contrasenaTemporal)
    }

    @Test
    fun `cambiarContrasena exitoso limpia la bandera y llama callback`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns
            Resultado.Exito(usuarioEjemplo.copy(debeCambiarContrasena = true))
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val actualizado = usuarioEjemplo.copy(
            contrasena = "nuevaClave1",
            debeCambiarContrasena = false
        )
        coEvery {
            usuarioRepository.cambiarContrasena("12.345.678-5", "Clave123", "nuevaClave1", true)
        } returns Resultado.Exito(actualizado)

        var exitoLlamado = false
        viewModel.cambiarContrasena("Clave123", "nuevaClave1", "nuevaClave1", hayInternet = true) {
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
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarContrasena("Clave123", "nuevaClave1", "otraClave1", hayInternet = true)

        assertEquals(
            "Las contraseñas no coinciden.",
            viewModel.uiState.value.errores["confirmacion"]
        )
        coVerify(exactly = 0) { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) }
    }

    @Test
    fun `cambiarContrasena con nueva clave corta no llama al repositorio`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.cambiarContrasena("Clave123", "corta", "corta", hayInternet = true)

        assertEquals(
            "La contraseña debe tener al menos 8 caracteres.",
            viewModel.uiState.value.errores["contrasenaNueva"]
        )
        coVerify(exactly = 0) { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) }
    }

    @Test
    fun `cambiarContrasena con error del repositorio guarda el mensaje`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) } returns
            Resultado.Error("La contraseña actual no coincide")

        viewModel.cambiarContrasena("incorrecta", "nuevaClave1", "nuevaClave1", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(
            "La contraseña actual no coincide",
            viewModel.uiState.value.errorCambioContrasena
        )
        assertFalse(viewModel.uiState.value.debeCambiarContrasena)
    }

    @Test
    fun `cambiarContrasena sin sesion activa informa el error`() = runTest {
        viewModel.cambiarContrasena("Clave123", "nuevaClave1", "nuevaClave1", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(
            "No hay un usuario con sesión activa.",
            viewModel.uiState.value.errorCambioContrasena
        )
        coVerify(exactly = 0) { usuarioRepository.cambiarContrasena(any(), any(), any(), any()) }
    }

    @Test
    fun `registrar con error del repositorio establece mensajeError`() = runTest {
        coEvery { usuarioRepository.registrar(any(), any()) } returns
            Resultado.Error("El usuario ya existe")

        viewModel.registrar(
            "Juan Pérez",
            "12.345.678-5",
            "Clave123",
            "SOLICITANTE",
            hayInternet = true
        )
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("El usuario ya existe", viewModel.uiState.value.mensajeError)
        assertNull(viewModel.uiState.value.usuarioLogueado)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `actualizarPerfil con error del repositorio establece mensajeError`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(usuarioEjemplo)
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { usuarioRepository.actualizarPerfil(any(), any()) } returns
            Resultado.Error("No se pudo actualizar el perfil")

        viewModel.actualizarPerfil("Juan Carlos", "")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("No se pudo actualizar el perfil", viewModel.uiState.value.mensajeError)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `cargarUsuarios exitoso guarda la lista en el estado`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns
            Resultado.Exito(usuarioEjemplo.copy(rol = "ADMINISTRADOR"))
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val usuarios = listOf(
            usuarioEjemplo,
            Usuario("11.111.111-1", "Ana Díaz", "Clave123", "SUPERVISOR")
        )
        coEvery { usuarioRepository.listarUsuarios(true, "ADMINISTRADOR") } returns
            Resultado.Exito(usuarios)

        viewModel.cargarUsuarios(hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(usuarios, viewModel.uiState.value.usuarios)
        assertFalse(viewModel.uiState.value.cargando)
        assertNull(viewModel.uiState.value.mensajeError)
    }

    @Test
    fun `cargarUsuarios con error guarda el mensaje`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns
            Resultado.Exito(usuarioEjemplo.copy(rol = "ADMINISTRADOR"))
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { usuarioRepository.listarUsuarios(any(), any()) } returns
            Resultado.Error("Sin permisos")

        viewModel.cargarUsuarios(hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Sin permisos", viewModel.uiState.value.mensajeError)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `cargarUsuarios sin sesion no llama al repositorio`() = runTest {
        viewModel.cargarUsuarios(hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 0) { usuarioRepository.listarUsuarios(any(), any()) }
    }

    @Test
    fun `cambiarRolUsuario exitoso actualiza la lista y muestra mensaje`() = runTest {
        val administrador = usuarioEjemplo.copy(rut = "1.000.005-K", rol = "ADMINISTRADOR")
        coEvery { usuarioRepository.login(any(), any(), any()) } returns Resultado.Exito(administrador)
        viewModel.login("1.000.005-K", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { usuarioRepository.listarUsuarios(any(), any()) } returns
            Resultado.Exito(listOf(usuarioEjemplo))
        viewModel.cargarUsuarios(hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val actualizado = usuarioEjemplo.copy(rol = "MANTENIMIENTO")
        coEvery {
            usuarioRepository.cambiarRolUsuario("12.345.678-5", "MANTENIMIENTO", true, "ADMINISTRADOR")
        } returns Resultado.Exito(actualizado)

        viewModel.cambiarRolUsuario("12.345.678-5", "MANTENIMIENTO", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Rol actualizado", viewModel.uiState.value.mensajeExito)
        assertEquals("MANTENIMIENTO", viewModel.uiState.value.usuarios.first().rol)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `cambiarRolUsuario con error guarda el mensaje`() = runTest {
        coEvery { usuarioRepository.login(any(), any(), any()) } returns
            Resultado.Exito(usuarioEjemplo.copy(rol = "ADMINISTRADOR"))
        viewModel.login("12.345.678-5", "Clave123", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        coEvery { usuarioRepository.cambiarRolUsuario(any(), any(), any(), any()) } returns
            Resultado.Error("No puedes cambiar tu propio rol")

        viewModel.cambiarRolUsuario("12.345.678-5", "ADMINISTRADOR", hayInternet = true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("No puedes cambiar tu propio rol", viewModel.uiState.value.mensajeError)
        assertFalse(viewModel.uiState.value.cargando)
    }
}
