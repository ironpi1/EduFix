package com.example.eduffixx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.repository.TicketRepository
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
    val mensajeExito: String? = null
)

class TicketViewModel(
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    init {
        // Observa la lista de Room en tiempo real
        viewModelScope.launch {
            ticketRepository.ticketsFlow.collect { listaLocales ->
                _uiState.update { it.copy(tickets = listaLocales) }
            }
        }
    }

    fun actualizarConexionYRefrescar(hayInternet: Boolean) {
        _uiState.update { it.copy(hayConexion = hayInternet) }
        viewModelScope.launch {
            ticketRepository.sincronizarConServidor(hayInternet)
        }
    }

    fun crearTicket(
        titulo: String,
        ubicacion: String,
        descripcion: String,
        imagenUri: String?,
        hayInternet: Boolean,
        onExito: () -> Unit = {}
    ) {
        if (titulo.isBlank() || ubicacion.isBlank() || descripcion.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Por favor, completa todos los campos.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            val nuevoTicket = Ticket(
                titulo = titulo,
                ubicacion = ubicacion,
                descripcion = descripcion,
                imagenUri = imagenUri
            )
            ticketRepository.crearTicket(nuevoTicket, hayInternet)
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
            ticketRepository.cambiarEstadoTicket(id, nuevoEstado, hayInternet)
        }
    }

    fun eliminarTicket(id: Int, hayInternet: Boolean) {
        viewModelScope.launch {
            ticketRepository.eliminarTicket(id, hayInternet)
            _uiState.update { it.copy(mensajeExito = "Reporte eliminado") }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}
