package com.example.capturadigitalmvildeprospectos.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProspectoDao {

    @Query("SELECT * FROM prospectos ORDER BY fechaCaptura DESC")
    fun obtenerTodosLosProspectos(): Flow<List<ProspectoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarProspecto(prospecto: ProspectoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(prospectos: List<ProspectoEntity>)

    @Update
    suspend fun actualizarProspecto(prospecto: ProspectoEntity)

    @Delete
    suspend fun eliminarProspecto(prospecto: ProspectoEntity)

    @Query("DELETE FROM prospectos WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("UPDATE prospectos SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarComoSincronizado(id: Long)

    @Query("SELECT * FROM prospectos WHERE sincronizado = 0")
    suspend fun obtenerPendientesSincronizacion(): List<ProspectoEntity>

    @Query("DELETE FROM prospectos WHERE sincronizado = 1")
    suspend fun eliminarSincronizados()
}