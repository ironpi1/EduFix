package com.example.eduffixx.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.eduffixx.data.model.Ticket

@Entity(tableName = "tickets_locales")
data class TicketLocal(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: Int? = null,
    val titulo: String,
    val ubicacion: String,
    val descripcion: String,
    val estado: String = "Pendiente",
    val imagenUri: String? = null,
    val creadoPor: String? = null,
    val syncEstado: String = SyncEstado.SINCRONIZADO.name
) {
    fun toDomain(): Ticket = Ticket(
        id = remoteId ?: localId,
        titulo = titulo,
        ubicacion = ubicacion,
        descripcion = descripcion,
        estado = estado,
        imagenUri = imagenUri,
        creadoPor = creadoPor
    )
}

enum class SyncEstado {
    SINCRONIZADO,
    PENDIENTE_CREAR,
    PENDIENTE_ACTUALIZAR,
    PENDIENTE_ELIMINAR
}
