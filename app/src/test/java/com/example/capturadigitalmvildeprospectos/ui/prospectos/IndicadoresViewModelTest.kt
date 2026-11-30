package com.example.capturadigitalmvildeprospectos.ui

import com.example.capturadigitalmvildeprospectos.data.remote.IndicadorApi
import com.example.capturadigitalmvildeprospectos.data.remote.IndicadorDetalle
import com.example.capturadigitalmvildeprospectos.data.remote.IndicadorResponse
import com.example.capturadigitalmvildeprospectos.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class IndicadoresViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var indicadorApi: IndicadorApi

    private val respuestaFake = IndicadorResponse(
        fecha = "2026-11-28T03:00:00.000Z",
        uf = IndicadorDetalle(codigo = "uf", nombre = "Unidad de fomento (UF)", valor = 38450.25),
        dolar = IndicadorDetalle(codigo = "dolar", nombre = "Dólar observado", valor = 975.50)
    )

    @Before
    fun setUp() {
        indicadorApi = mockk()
    }

    @Test
    fun `al iniciar carga indicadores correctamente y expone estado Exito`() = runTest {
        coEvery { indicadorApi.obtenerIndicadores() } returns respuestaFake

        val viewModel = IndicadoresViewModel(indicadorApi)

        val estado = viewModel.uiState.value
        assertTrue(estado is IndicadoresUiState.Exito)
        val datos = (estado as IndicadoresUiState.Exito).datos
        assertEquals(38450.25, datos.uf.valor, 0.01)
        assertEquals(975.50, datos.dolar.valor, 0.01)
        coVerify(exactly = 1) { indicadorApi.obtenerIndicadores() }
    }

    @Test
    fun `cuando falla la API expone estado Error con mensaje descriptivo`() = runTest {
        coEvery { indicadorApi.obtenerIndicadores() } throws RuntimeException("Timeout de red")

        val viewModel = IndicadoresViewModel(indicadorApi)

        val estado = viewModel.uiState.value
        assertTrue(estado is IndicadoresUiState.Error)
        assertEquals(
            "No se pudieron cargar los indicadores",
            (estado as IndicadoresUiState.Error).mensaje
        )
    }

    @Test
    fun `cargarIndicadores actualiza de Error a Exito al reintentar`() = runTest {
        coEvery { indicadorApi.obtenerIndicadores() } throws RuntimeException("Sin internet")
        val viewModel = IndicadoresViewModel(indicadorApi)
        assertTrue(viewModel.uiState.value is IndicadoresUiState.Error)

        coEvery { indicadorApi.obtenerIndicadores() } returns respuestaFake
        viewModel.cargarIndicadores()

        val estadoFinal = viewModel.uiState.value
        assertTrue(estadoFinal is IndicadoresUiState.Exito)
        assertEquals(38450.25, (estadoFinal as IndicadoresUiState.Exito).datos.uf.valor, 0.01)
        coVerify(exactly = 2) { indicadorApi.obtenerIndicadores() }
    }
}