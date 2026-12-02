package com.example.eduffixx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val usuarioLogueado: Usuario? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null
)

class AuthViewModel(
    private val usuarioRepository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(rut: String, contrasena: String, hayInternet: Boolean, onExito: () -> Unit = {}) {
        if (rut.isBlank() || contrasena.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Ingresa tu RUT y contraseña.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            when (val resultado = usuarioRepository.login(rut, contrasena, hayInternet)) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            usuarioLogueado = resultado.datos,
                            mensajeExito = "Bienvenido ${resultado.datos.nombre}"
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

    fun registrar(nombre: String, rut: String, contrasena: String, rol: String, hayInternet: Boolean, onExito: () -> Unit = {}) {
        if (nombre.isBlank() || rut.isBlank() || contrasena.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Por favor, completa todos los campos para registrarte.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            val nuevoUsuario = Usuario(rut = rut, nombre = nombre, contrasena = contrasena, rol = rol)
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

    fun actualizarPerfil(nuevoNombre: String, nuevaContrasena: String, onExito: () -> Unit = {}) {
        val usuarioActual = _uiState.value.usuarioLogueado ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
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

    fun cerrarSesion() {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            _uiState.update { AuthUiState() }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}
