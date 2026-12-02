package com.example.eduffixx.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.eduffixx.data.model.Usuario

@Entity(tableName = "usuarios_locales")
data class UsuarioLocal(
    @PrimaryKey
    val rut: String,
    val nombre: String,
    val contrasena: String,
    val rol: String,
    val esSesionActiva: Boolean = false
) {
    fun toDomain(): Usuario = Usuario(
        rut = rut,
        nombre = nombre,
        contrasena = contrasena,
        rol = rol
    )
}
