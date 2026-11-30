package com.example.capturadigitalmvildeprospectos.data.remote

import com.example.capturadigitalmvildeprospectos.data.local.ProspectoEntity
import retrofit2.Response
import retrofit2.http.*

interface ProspectoApi {

    // READ - Obtener todos los prospectos desde Neon
    @GET("api/prospectos")
    suspend fun obtenerProspectos(): List<ProspectoEntity>

    // CREATE - Guardar en Neon y recibir el prospecto con su ID real de PostgreSQL
    @POST("api/prospectos")
    suspend fun enviarProspecto(@Body prospecto: ProspectoEntity): Response<ProspectoEntity>

    // UPDATE - Editar un prospecto existente en Neon
    @PUT("api/prospectos/{id}")
    suspend fun actualizarProspecto(
        @Path("id") id: Long,
        @Body prospecto: ProspectoEntity
    ): Response<ProspectoEntity>

    // DELETE - Eliminar un prospecto de Neon
    @DELETE("api/prospectos/{id}")
    suspend fun eliminarProspecto(@Path("id") id: Long): Response<Unit>
}