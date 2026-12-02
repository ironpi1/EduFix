package com.example.eduffixx.viewmodel

import com.example.eduffixx.data.model.Ticket

data class TicketUiState(
    val tickets: List<Ticket> = emptyList(),
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val temperaturaSanBernardo: String? = null,
    val condicionClima: String? = null
)