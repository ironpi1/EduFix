package com.example.eduffixx.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduffixx.data.model.RolUsuario
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.CloudinaryUploader
import com.example.eduffixx.data.repository.TicketRepository
import com.example.eduffixx.util.Validadores
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TicketUiState(
    val tickets: List<Ticket> = emptyList(),
    val cargando: Boolean = false,
    val hayConexion: Boolean = true,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val camposValidados: Set<String> = emptySet()
)

class TicketViewModel(
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private var observarJob: Job? = null
    private var rutActual: String = ""
    private var rolActual: String = ""

    fun configurarSesion(rut: String, rol: String) {
        rutActual = rut
        rolActual = rol
        observarTickets()
    }

    private fun observarTickets() {
        observarJob?.cancel()
        val rol = RolUsuario.desdeString(rolActual)
        val creadoPor = if (rol.puedeVerTodosLosTickets()) null else rutActual
        observarJob = viewModelScope.launch {
            ticketRepository.obtenerTicketsFlow(creadoPor).collect { listaLocales ->
                _uiState.update { it.copy(tickets = listaLocales) }
            }
        }
    }

    fun actualizarConexionYRefrescar(hayInternet: Boolean) {
        _uiState.update { it.copy(hayConexion = hayInternet) }
        viewModelScope.launch {
            ticketRepository.sincronizarConServidor(hayInternet, rutActual, rolActual)
        }
    }

    fun crearTicket(
        context: Context,
        titulo: String,
        ubicacion: String,
        descripcion: String,
        imagenUri: String?,
        hayInternet: Boolean,
        onExito: () -> Unit = {}
    ) {
        val errores = buildMap {
            Validadores.validarTitulo(titulo)?.let { put("titulo", it) }
            Validadores.validarUbicacion(ubicacion)?.let { put("ubicacion", it) }
            Validadores.validarDescripcion(descripcion)?.let { put("descripcion", it) }
        }
        _uiState.update {
            it.copy(
                errores = errores,
                camposValidados = it.camposValidados + setOf("titulo", "ubicacion", "descripcion")
            )
        }
        if (errores.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(cargando = true, errores = emptyMap(), mensajeError = null, mensajeExito = null)
            }
<<<<<<< HEAD
=======
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
>>>>>>> 3aa4a5eba21f95419060bc21ab491ddb22a5fbe9

            val uriFinal: String? = if (hayInternet && !imagenUri.isNullOrBlank()) {
                val urlNube = CloudinaryUploader.asegurarUrlPublica(context, imagenUri)
                if (urlNube == null) {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "No se pudo subir la imagen. Revisa tu conexión e intenta de nuevo."
                        )
                    }
                    return@launch
                }
                urlNube
            } else {
                imagenUri
            }
<<<<<<< HEAD
=======

>>>>>>> 3aa4a5eba21f95419060bc21ab491ddb22a5fbe9
            val nuevoTicket = Ticket(
                titulo = titulo,
                ubicacion = ubicacion,
                descripcion = descripcion,
                imagenUri = uriFinal,
                creadoPor = rutActual
            )
            ticketRepository.crearTicket(nuevoTicket, hayInternet, rutActual, rolActual)
            _uiState.update {
                it.copy(
                    cargando = false,
                    mensajeExito = if (hayInternet) "Reporte enviado con éxito" else "Reporte guardado localmente (se sincronizará al conectar)"
                )
            }
            onExito()
        }
    }

    fun cambiarEstadoTicket(id: Int, nuevoEstado: String, hayInternet: Boolean) {
        viewModelScope.launch {
            ticketRepository.cambiarEstadoTicket(id, nuevoEstado, hayInternet, rutActual, rolActual)
        }
    }

    fun eliminarTicket(id: Int, hayInternet: Boolean) {
        viewModelScope.launch {
            ticketRepository.eliminarTicket(id, hayInternet, rutActual, rolActual)
            _uiState.update { it.copy(mensajeExito = "Reporte eliminado") }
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