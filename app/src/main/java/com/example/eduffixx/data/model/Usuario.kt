package com.example.eduffixx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey
    val rut: String,
    val nombre: String,
    val contrasena: String,
    val rol: String
)
