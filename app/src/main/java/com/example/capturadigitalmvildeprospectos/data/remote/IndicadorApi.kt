package com.example.capturadigitalmvildeprospectos.data.remote

import retrofit2.http.GET

data class IndicadorResponse(
    val fecha: String,
    val uf: IndicadorDetalle,
    val dolar: IndicadorDetalle
)

data class IndicadorDetalle(
    val codigo: String,
    val nombre: String,
    val valor: Double
)

interface IndicadorApi {
    @GET("api")
    suspend fun obtenerIndicadores(): IndicadorResponse
}