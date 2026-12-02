package com.example.eduffixx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eduffixx.data.remote.dto.CurrentWeatherDto
import com.example.eduffixx.data.repository.ClimaRepository
import com.example.eduffixx.data.repository.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClimaUiState(
    val clima: CurrentWeatherDto? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)

class ClimaViewModel(
    private val climaRepository: ClimaRepository = ClimaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClimaUiState())
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    fun cargarClimaSanBernardo() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            when (val res = climaRepository.obtenerClimaActual()) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            clima = res.datos
                        )
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = res.mensaje
                        )
                    }
                }
                is Resultado.Cargando -> {}
            }
        }
    }
}
