package com.example.eduffixx.data.repository

sealed class Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String, val codigoHttp: Int? = null) : Resultado<Nothing>()
    object Cargando : Resultado<Nothing>()
}
