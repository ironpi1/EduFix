package com.example.eduffixx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.eduffixx.data.repository.ClimaRepository
import com.example.eduffixx.data.repository.TicketRepository
import com.example.eduffixx.data.repository.UsuarioRepository

class AppViewModelFactory(
    private val usuarioRepository: UsuarioRepository,
    private val ticketRepository: TicketRepository,
    private val climaRepository: ClimaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(usuarioRepository) as T
            }
            modelClass.isAssignableFrom(TicketViewModel::class.java) -> {
                TicketViewModel(ticketRepository) as T
            }
            modelClass.isAssignableFrom(ClimaViewModel::class.java) -> {
                ClimaViewModel(climaRepository) as T
            }
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
