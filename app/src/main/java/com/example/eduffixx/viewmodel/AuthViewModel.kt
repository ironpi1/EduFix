package com.example.eduffixx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduffixx.data.model.RolUsuario
import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.UsuarioRepository
import com.example.eduffixx.util.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val usuarioLogueado: Usuario? = null,
    val verificandoSesion: Boolean = true,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val usuarios: List<Usuario> = emptyList(),
    val errores: Map<String, String> = emptyMap(),
    val camposValidados: Set<String> = emptySet(),
    // Flujo de recuperación de contraseña.
    val contrasenaTemporal: String? = null,
    val errorRecuperacion: String? = null,
    val debeCambiarContrasena: Boolean = false,
    val errorCambioContrasena: String? = null
)

class AuthViewModel(
    private val usuarioRepository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        comprobarSesionGuardada()
    }

    fun comprobarSesionGuardada() {
        viewModelScope.launch {
            val usuarioGuardado = usuarioRepository.obtenerSesionGuardada()
            _uiState.update {
                it.copy(
                    usuarioLogueado = usuarioGuardado,
                    verificandoSesion = false
                )
            }
        }
    }

    private fun registrarValidacion(errores: Map<String, String>, campos: Set<String>) {
        _uiState.update {
            it.copy(errores = errores, camposValidados = it.camposValidados + campos)
        }
    }

    fun login(rut: String, contrasena: String, hayInternet: Boolean, onExito: () -> Unit = {}) {
        val errores = buildMap {
            Validadores.validarIdentificadorLogin(rut)?.let { put("rut", it) }
            Validadores.validarContrasenaObligatoria(contrasena)?.let { put("contrasena", it) }
        }
        registrarValidacion(errores, setOf("rut", "contrasena"))
        if (errores.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(cargando = true, errores = emptyMap(), mensajeError = null, mensajeExito = null)
            }
            when (val resultado = usuarioRepository.login(rut, contrasena, hayInternet)) {
                is Resultado.Exito -> {
                    val requiereCambio = resultado.datos.debeCambiarContrasena
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            usuarioLogueado = resultado.datos,
                            debeCambiarContrasena = requiereCambio,
                            mensajeExito = if (requiereCambio) null else "Bienvenido ${resultado.datos.nombre}"
                        )
                    }
                    // Si la clave es temporal, MainActivity muestra el cambio obligatorio.
                    if (!requiereCambio) {
                        onExito()
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun registrar(nombre: String, rut: String, contrasena: String, rol: String, hayInternet: Boolean, onExito: () -> Unit = {}) {
        val errores = buildMap {
            Validadores.validarNombre(nombre)?.let { put("nombre", it) }
            Validadores.validarRut(rut)?.let { put("rut", it) }
            Validadores.validarContrasena(contrasena)?.let { put("contrasena", it) }
        }
        registrarValidacion(errores, setOf("nombre", "rut", "contrasena"))
        if (errores.isNotEmpty()) {
            return
        }

        // Validación con manejo de excepción: el registro público siempre queda como SOLICITANTE.
        val rolValidado = try {
            RolUsuario.desdeString(rol).nombre
        } catch (e: IllegalArgumentException) {
            _uiState.update { it.copy(mensajeError = "Rol inválido.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(cargando = true, errores = emptyMap(), mensajeError = null, mensajeExito = null)
            }
            val nuevoUsuario = Usuario(rut = rut, nombre = nombre, contrasena = contrasena, rol = rolValidado)
            when (val resultado = usuarioRepository.registrar(nuevoUsuario, hayInternet)) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            usuarioLogueado = resultado.datos,
                            mensajeExito = "Cuenta registrada con éxito"
                        )
                    }
                    onExito()
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun recuperarContrasena(rut: String, hayInternet: Boolean) {
        val errorRut = Validadores.validarIdentificadorLogin(rut)
        registrarValidacion(
            errores = if (errorRut != null) mapOf("rut" to errorRut) else emptyMap(),
            campos = setOf("rut")
        )
        if (errorRut != null) {
            _uiState.update { it.copy(errorRecuperacion = null, contrasenaTemporal = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    errores = emptyMap(),
                    errorRecuperacion = null,
                    contrasenaTemporal = null
                )
            }
            when (val resultado = usuarioRepository.recuperarContrasena(rut.trim(), hayInternet)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(cargando = false, contrasenaTemporal = resultado.datos)
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, errorRecuperacion = resultado.mensaje)
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun limpiarRecuperacion() {
        _uiState.update {
            it.copy(
                contrasenaTemporal = null,
                errorRecuperacion = null,
                errores = emptyMap(),
                camposValidados = emptySet()
            )
        }
    }

    fun cambiarContrasena(
        contrasenaActual: String,
        contrasenaNueva: String,
        confirmacion: String,
        hayInternet: Boolean,
        onExito: () -> Unit = {}
    ) {
        val usuarioActual = _uiState.value.usuarioLogueado
        if (usuarioActual == null) {
            _uiState.update { it.copy(errorCambioContrasena = "No hay un usuario con sesión activa.") }
            return
        }

        val errores = buildMap {
            Validadores.validarContrasenaObligatoria(contrasenaActual)?.let { put("contrasenaActual", it) }
            Validadores.validarContrasena(contrasenaNueva)?.let { put("contrasenaNueva", it) }
            Validadores.validarConfirmacion(contrasenaNueva, confirmacion)?.let { put("confirmacion", it) }
        }
        registrarValidacion(
            errores,
            setOf("contrasenaActual", "contrasenaNueva", "confirmacion")
        )
        if (errores.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    errores = emptyMap(),
                    errorCambioContrasena = null,
                    mensajeExito = null
                )
            }
            val resultado = usuarioRepository.cambiarContrasena(
                usuarioActual.rut,
                contrasenaActual,
                contrasenaNueva,
                hayInternet
            )
            when (resultado) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            usuarioLogueado = resultado.datos,
                            debeCambiarContrasena = false,
                            contrasenaTemporal = null,
                            mensajeExito = "Contraseña actualizada"
                        )
                    }
                    onExito()
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, errorCambioContrasena = resultado.mensaje)
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun actualizarPerfil(
        nuevoNombre: String,
        nuevaContrasena: String,
        confirmacion: String = "",
        onExito: () -> Unit = {}
    ) {
        val usuarioActual = _uiState.value.usuarioLogueado ?: return

        val errores = buildMap {
            Validadores.validarNombre(nuevoNombre)?.let { put("nombre", it) }
            if (nuevaContrasena.isNotEmpty()) {
                Validadores.validarContrasena(nuevaContrasena)?.let { put("contrasena", it) }
                Validadores.validarConfirmacion(nuevaContrasena, confirmacion)?.let {
                    put("confirmacion", it)
                }
            }
        }
        val camposValidados = buildSet {
            add("nombre")
            if (nuevaContrasena.isNotEmpty()) {
                add("contrasena")
                add("confirmacion")
            }
        }
        registrarValidacion(errores, camposValidados)
        if (errores.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(cargando = true, errores = emptyMap(), mensajeError = null, mensajeExito = null)
            }
            val contrasenaFinal = if (nuevaContrasena.isBlank()) usuarioActual.contrasena else nuevaContrasena
            val usuarioActualizado = usuarioActual.copy(nombre = nuevoNombre, contrasena = contrasenaFinal)
            when (val resultado = usuarioRepository.actualizarPerfil(usuarioActual.rut, usuarioActualizado)) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            usuarioLogueado = resultado.datos,
                            mensajeExito = "Perfil actualizado"
                        )
                    }
                    onExito()
                }
                is Resultado.Error -> {
                    _uiState.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun cargarUsuarios(hayInternet: Boolean) {
        val usuarioActual = _uiState.value.usuarioLogueado ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = usuarioRepository.listarUsuarios(hayInternet, usuarioActual.rol)) {
                is Resultado.Exito -> _uiState.update { it.copy(cargando = false, usuarios = resultado.datos) }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun cambiarRolUsuario(rutObjetivo: String, nuevoRol: String, hayInternet: Boolean) {
        val usuarioActual = _uiState.value.usuarioLogueado ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            when (val resultado = usuarioRepository.cambiarRolUsuario(rutObjetivo, nuevoRol, hayInternet, usuarioActual.rol)) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeExito = "Rol actualizado",
                            usuarios = it.usuarios.map { u -> if (u.rut == rutObjetivo) resultado.datos else u }
                        )
                    }
                }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            _uiState.update { AuthUiState(verificandoSesion = false) }
        }
    }

    fun limpiarError(campo: String) {
        _uiState.update {
            it.copy(
                errores = it.errores - campo,
                camposValidados = it.camposValidados - campo
            )
        }
    }

    fun limpiarErrores() {
        _uiState.update { it.copy(errores = emptyMap(), camposValidados = emptySet()) }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}
