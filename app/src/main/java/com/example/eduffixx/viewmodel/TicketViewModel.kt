package com.example.eduffixx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.repository.Resultado
import com.example.eduffixx.data.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketViewModel(
    private val ticketRepository: TicketRepository = TicketRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    fun cargarTickets() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = ticketRepository.obtenerTickets()) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            tickets = resultado.datos
                        )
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

    fun crearTicket(titulo: String, ubicacion: String, descripcion: String, onExito: () -> Unit = {}) {
        if (titulo.isBlank() || ubicacion.isBlank() || descripcion.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Por favor, completa todos los campos.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
            val nuevoTicket = Ticket(
                titulo = titulo,
                ubicacion = ubicacion,
                descripcion = descripcion
            )
            when (val resultado = ticketRepository.crearTicket(nuevoTicket)) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeExito = "Reporte enviado con éxito"
                        )
                    }
                    cargarTickets()
                    onExito()
                }
                is Resultado.Error -> {
                    _uiState.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun cambiarEstadoTicket(id: Int, nuevoEstado: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = ticketRepository.cambiarEstadoTicket(id, nuevoEstado)) {
                is Resultado.Exito -> {
                    cargarTickets()
                }
                is Resultado.Error -> {
                    _uiState.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun eliminarTicket(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val resultado = ticketRepository.eliminarTicket(id)) {
                is Resultado.Exito -> {
                    _uiState.update { it.copy(mensajeExito = "Reporte eliminado") }
                    cargarTickets()
                }
                is Resultado.Error -> {
                    _uiState.update { it.copy(cargando = false, mensajeError = resultado.mensaje) }
                }
                is Resultado.Cargando -> {}
            }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}
