package com.example.capturadigitalmvildeprospectos.data.repository

import com.example.capturadigitalmvildeprospectos.data.local.ProspectoDao
import com.example.capturadigitalmvildeprospectos.data.local.ProspectoEntity
import com.example.capturadigitalmvildeprospectos.data.remote.ProspectoApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProspectoRepository @Inject constructor(
    private val prospectoDao: ProspectoDao,
    private val prospectoApi: ProspectoApi
) {
    fun obtenerProspectos(): Flow<List<ProspectoEntity>> = prospectoDao.obtenerTodosLosProspectos()

    // CREATE: Guarda local y sincroniza con Neon conservando el ID real de PostgreSQL
    suspend fun guardarProspectoLocal(
        nombre: String, email: String, telefono: String,
        nivelEducativo: String, cursoInteres: String,
        modalidad: String, canalContacto: String, observaciones: String
    ) {
        val nuevoProspecto = ProspectoEntity(
            nombre = nombre, email = email, telefono = telefono,
            nivelEducativo = nivelEducativo, cursoInteres = cursoInteres,
            modalidad = modalidad, canalContacto = canalContacto,
            observaciones = observaciones,
            sincronizado = false
        )

        val idGenerado = prospectoDao.insertarProspecto(nuevoProspecto)

        try {
            val response = prospectoApi.enviarProspecto(nuevoProspecto.copy(id = idGenerado))
            if (response.isSuccessful) {
                val remoto = response.body()
                if (remoto != null) {
                    if (remoto.id != idGenerado) {
                        prospectoDao.eliminarPorId(idGenerado)
                    }
                    prospectoDao.insertarProspecto(remoto.copy(sincronizado = true))
                } else {
                    prospectoDao.marcarComoSincronizado(idGenerado)
                }
            }
        } catch (e: Exception) {
            // Permanece como sincronizado = false en Room para WorkManager
        }
    }

    // READ: Descarga desde Neon y actualiza Room sin borrar los pendientes offline
    suspend fun sincronizarDesdeNube(): Boolean {
        return try {
            val remotos = prospectoApi.obtenerProspectos().map { it.copy(sincronizado = true) }
            prospectoDao.eliminarSincronizados()
            prospectoDao.insertarTodos(remotos)
            true
        } catch (e: Exception) {
            false
        }
    }

    // UPDATE: Edita en Neon y actualiza en Room
    suspend fun actualizarProspecto(prospecto: ProspectoEntity): Boolean {
        return try {
            val response = prospectoApi.actualizarProspecto(prospecto.id, prospecto)
            if (response.isSuccessful) {
                val actualizado = response.body()?.copy(sincronizado = true)
                    ?: prospecto.copy(sincronizado = true)
                prospectoDao.actualizarProspecto(actualizado)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    // DELETE: Elimina en Neon y borra de Room
    suspend fun eliminarProspecto(prospecto: ProspectoEntity): Boolean {
        return try {
            val response = prospectoApi.eliminarProspecto(prospecto.id)
            if (response.isSuccessful || response.code() == 404) {
                prospectoDao.eliminarProspecto(prospecto)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    // Envía pendientes offline acumulados en Room
    suspend fun sincronizarPendientes(): Boolean {
        return try {
            val pendientes = prospectoDao.obtenerPendientesSincronizacion()
            for (prospecto in pendientes) {
                val response = prospectoApi.enviarProspecto(prospecto)
                if (response.isSuccessful) {
                    val remoto = response.body()
                    if (remoto != null) {
                        if (remoto.id != prospecto.id) {
                            prospectoDao.eliminarPorId(prospecto.id)
                        }
                        prospectoDao.insertarProspecto(remoto.copy(sincronizado = true))
                    } else {
                        prospectoDao.marcarComoSincronizado(prospecto.id)
                    }
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}