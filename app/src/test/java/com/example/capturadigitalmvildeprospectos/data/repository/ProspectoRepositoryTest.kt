package com.example.capturadigitalmvildeprospectos.data.repository

import com.example.capturadigitalmvildeprospectos.data.local.ProspectoDao
import com.example.capturadigitalmvildeprospectos.data.local.ProspectoEntity
import com.example.capturadigitalmvildeprospectos.data.remote.ProspectoApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class ProspectoRepositoryTest {

    private lateinit var dao: ProspectoDao
    private lateinit var api: ProspectoApi
    private lateinit var repository: ProspectoRepository

    private val prospectoEjemplo = ProspectoEntity(
        id = 10L,
        nombre = "Ana Pérez",
        email = "ana@duoc.cl",
        telefono = "911223344",
        nivelEducativo = "Educación Superior",
        cursoInteres = "Desarrollo Android",
        modalidad = "Online",
        canalContacto = "Correo",
        observaciones = "Interesada en beca",
        sincronizado = true
    )

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        api = mockk(relaxed = true)
        repository = ProspectoRepository(prospectoDao = dao, prospectoApi = api)
    }

    @Test
    fun `guardarProspectoLocal guarda en Room y sincroniza cuando API responde OK`() = runTest {
        coEvery { dao.insertarProspecto(any()) } returns 10L
        coEvery { api.enviarProspecto(any()) } returns Response.success(prospectoEjemplo)

        repository.guardarProspectoLocal(
            nombre = "Ana Pérez",
            email = "ana@duoc.cl",
            telefono = "911223344",
            nivelEducativo = "Educación Superior",
            cursoInteres = "Desarrollo Android",
            modalidad = "Online",
            canalContacto = "Correo",
            observaciones = "Interesada en beca"
        )

        coVerify(exactly = 2) { dao.insertarProspecto(any()) }
        coVerify { dao.insertarProspecto(match { it.id == 10L && it.sincronizado }) }
    }

    @Test
    fun `guardarProspectoLocal mantiene sincronizado en false si falla la red`() = runTest {
        coEvery { dao.insertarProspecto(any()) } returns 10L
        coEvery { api.enviarProspecto(any()) } throws RuntimeException("Sin conexión")

        repository.guardarProspectoLocal(
            nombre = "Ana Pérez",
            email = "ana@duoc.cl",
            telefono = "911223344",
            nivelEducativo = "Educación Superior",
            cursoInteres = "Desarrollo Android",
            modalidad = "Online",
            canalContacto = "Correo",
            observaciones = ""
        )

        coVerify(exactly = 1) { dao.insertarProspecto(match { !it.sincronizado }) }
    }

    @Test
    fun `sincronizarPendientes envia registros locales y los marca sincronizados`() = runTest {
        val pendiente = prospectoEjemplo.copy(id = 5L, sincronizado = false)
        coEvery { dao.obtenerPendientesSincronizacion() } returns listOf(pendiente)
        coEvery { api.enviarProspecto(any()) } returns Response.success(pendiente.copy(id = 5L, sincronizado = true))

        val resultado = repository.sincronizarPendientes()

        assertTrue(resultado)
        coVerify { dao.insertarProspecto(match { it.id == 5L && it.sincronizado }) }
    }

    @Test
    fun `sincronizarDesdeNube reemplaza sincronizados y guarda lista remota`() = runTest {
        coEvery { api.obtenerProspectos() } returns listOf(prospectoEjemplo)

        val resultado = repository.sincronizarDesdeNube()

        assertTrue(resultado)
        coVerify(exactly = 1) { dao.eliminarSincronizados() }
        coVerify(exactly = 1) { dao.insertarTodos(match { it.size == 1 && it.first().sincronizado }) }
    }

    @Test
    fun `actualizarProspecto actualiza en API y Room cuando responde OK`() = runTest {
        val editado = prospectoEjemplo.copy(telefono = "999888777")
        coEvery { api.actualizarProspecto(10L, editado) } returns Response.success(editado)

        val resultado = repository.actualizarProspecto(editado)

        assertTrue(resultado)
        coVerify(exactly = 1) { dao.actualizarProspecto(match { it.telefono == "999888777" && it.sincronizado }) }
    }

    @Test
    fun `eliminarProspecto elimina en API y Room cuando responde OK`() = runTest {
        coEvery { api.eliminarProspecto(10L) } returns Response.success(Unit)

        val resultado = repository.eliminarProspecto(prospectoEjemplo)

        assertTrue(resultado)
        coVerify(exactly = 1) { dao.eliminarProspecto(prospectoEjemplo) }
    }

    @Test
    fun `eliminarProspecto retorna false y no borra local si API da error 500`() = runTest {
        coEvery { api.eliminarProspecto(10L) } returns Response.error(500, mockk<ResponseBody>(relaxed = true))

        val resultado = repository.eliminarProspecto(prospectoEjemplo)

        assertFalse(resultado)
        coVerify(exactly = 0) { dao.eliminarProspecto(any()) }
    }
}