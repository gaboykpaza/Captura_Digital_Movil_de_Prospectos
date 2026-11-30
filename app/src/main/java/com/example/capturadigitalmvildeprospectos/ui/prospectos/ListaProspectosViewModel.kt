package com.example.capturadigitalmvildeprospectos.ui.prospectos

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.capturadigitalmvildeprospectos.data.local.ProspectoEntity
import com.example.capturadigitalmvildeprospectos.data.repository.ProspectoRepository
import com.example.capturadigitalmvildeprospectos.data.sync.SyncProspectosWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListaProspectosViewModel @Inject constructor(
    private val repository: ProspectoRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    init {
        val syncRequest = OneTimeWorkRequestBuilder<SyncProspectosWorker>().build()
        WorkManager.getInstance(context).enqueue(syncRequest)

        viewModelScope.launch {
            repository.sincronizarPendientes()
            repository.sincronizarDesdeNube()
        }
    }

    val prospectos: StateFlow<List<ProspectoEntity>> = repository.obtenerProspectos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun sincronizarManualmente() {
        viewModelScope.launch {
            _cargando.value = true
            repository.sincronizarPendientes()
            val exito = repository.sincronizarDesdeNube()
            _mensaje.value = if (exito) {
                "Lista actualizada desde la nube"
            } else {
                "Sin conexión con el servidor: mostrando datos locales"
            }
            _cargando.value = false
        }
    }

    private fun sincronizarPendientesAhora() {
        val restricciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWorkRequest = OneTimeWorkRequestBuilder<SyncProspectosWorker>()
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(context).enqueue(syncWorkRequest)
    }

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun recargarDesdeNube() {
        viewModelScope.launch {
            _cargando.value = true
            val exito = repository.sincronizarDesdeNube()
            _mensaje.value = if (exito) {
                "Lista actualizada desde la nube"
            } else {
                "Sin conexión con el servidor: mostrando datos locales"
            }
            _cargando.value = false
        }
    }

    fun editarProspecto(prospectoActualizado: ProspectoEntity) {
        viewModelScope.launch {
            _cargando.value = true
            val exito = repository.actualizarProspecto(prospectoActualizado)
            _mensaje.value = if (exito) {
                "Prospecto actualizado correctamente"
            } else {
                "Error al actualizar en el servidor"
            }
            _cargando.value = false
        }
    }

    fun eliminarProspecto(prospecto: ProspectoEntity) {
        viewModelScope.launch {
            _cargando.value = true
            val exito = repository.eliminarProspecto(prospecto)
            _mensaje.value = if (exito) {
                "Prospecto eliminado"
            } else {
                "Error al eliminar en el servidor"
            }
            _cargando.value = false
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}