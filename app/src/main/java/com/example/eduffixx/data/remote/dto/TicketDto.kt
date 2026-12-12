package com.example.eduffixx.data.remote.dto

import com.example.eduffixx.data.model.Ticket

data class TicketDto(
    val id: Int? = null,
    val titulo: String,
    val ubicacion: String,
    val descripcion: String,
    val estado: String = "Pendiente",
    val imagenUri: String? = null,
    val creadoPor: String? = null
) {
    fun toDomain(): Ticket = Ticket(
        id = id ?: 0,
        titulo = titulo,
        ubicacion = ubicacion,
        descripcion = descripcion,
        estado = estado,
        imagenUri = imagenUri,
        creadoPor = creadoPor
    )
}

fun Ticket.toDto(): TicketDto = TicketDto(
    id = if (id == 0) null else id,
    titulo = titulo,
    ubicacion = ubicacion,
    descripcion = descripcion,
    estado = estado,
    imagenUri = imagenUri,
    creadoPor = creadoPor
)
