package com.example.eduffixx.data.remote.dto

// Cuerpo para pedir la clave temporal. Solo se envía el RUT.
data class RecuperarContrasenaRequest(
    val rut: String
)

// Respuesta del backend con la clave temporal (solo para esta demo sin correo).
data class RecuperarContrasenaResponse(
    val contrasenaTemporal: String
)

// Cuerpo para cambiar la contraseña desde la app.
data class CambiarContrasenaRequest(
    val contrasenaActual: String,
    val contrasenaNueva: String
)
