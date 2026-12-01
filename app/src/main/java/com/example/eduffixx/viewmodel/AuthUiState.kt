package com.example.eduffixx.viewmodel

import com.example.eduffixx.data.model.Usuario

data class AuthUiState(
    val usuarioLogueado: Usuario? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null
)
