package com.example.eduffixx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val ubicacion: String,
    val descripcion: String,
    val estado: String = "Pendiente",
    val imagenUri: String? = null,
    val creadoPor: String? = null
)
