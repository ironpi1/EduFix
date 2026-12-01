package com.example.eduffixx.data.remote.dto

import com.example.eduffixx.data.model.Ticket

data class TicketDto(
    val id: Int = 0,
    val titulo: String,
    val ubicacion: String,
    val descripcion: String,
    val estado: String = "Pendiente",
    val imagenUri: String? = null
) {
    fun toDomain(): Ticket = Ticket(
        id = id,
        titulo = titulo,
        ubicacion = ubicacion,
        descripcion = descripcion,
        estado = estado,
        imagenUri = imagenUri
    )
}

fun Ticket.toDto(): TicketDto = TicketDto(
    id = id,
    titulo = titulo,
    ubicacion = ubicacion,
    descripcion = descripcion,
    estado = estado,
    imagenUri = imagenUri
)
