package com.example.capturadigitalmvildeprospectos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capturadigitalmvildeprospectos.data.remote.IndicadorApi
import com.example.capturadigitalmvildeprospectos.data.remote.IndicadorResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface IndicadoresUiState {
    data object Cargando : IndicadoresUiState
    data class Exito(val datos: IndicadorResponse) : IndicadoresUiState
    data class Error(val mensaje: String) : IndicadoresUiState
}

@HiltViewModel
class IndicadoresViewModel @Inject constructor(
    private val indicadorApi: IndicadorApi
) : ViewModel() {

    private val _uiState = MutableStateFlow<IndicadoresUiState>(IndicadoresUiState.Cargando)
    val uiState: StateFlow<IndicadoresUiState> = _uiState.asStateFlow()

    init {
        cargarIndicadores()
    }

    fun cargarIndicadores() {
        viewModelScope.launch {
            _uiState.value = IndicadoresUiState.Cargando
            try {
                val respuesta = indicadorApi.obtenerIndicadores()
                _uiState.value = IndicadoresUiState.Exito(respuesta)
            } catch (e: Exception) {
                _uiState.value = IndicadoresUiState.Error("No se pudieron cargar los indicadores")
            }
        }
    }
}