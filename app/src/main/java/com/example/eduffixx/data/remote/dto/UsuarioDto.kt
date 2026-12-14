package com.example.eduffixx.data.remote.dto

import com.example.eduffixx.data.model.Usuario

data class UsuarioDto(
    val rut: String,
    val nombre: String,
    val contrasena: String,
    val rol: String,
    val debeCambiarContrasena: Boolean = false
) {
    fun toDomain(): Usuario = Usuario(
        rut = rut,
        nombre = nombre,
        contrasena = contrasena,
        rol = rol,
        debeCambiarContrasena = debeCambiarContrasena
    )
}

fun Usuario.toDto(): UsuarioDto = UsuarioDto(
    rut = rut,
    nombre = nombre,
    contrasena = contrasena,
    rol = rol,
    debeCambiarContrasena = debeCambiarContrasena
)
