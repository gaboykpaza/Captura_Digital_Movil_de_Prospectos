package com.example.capturadigitalmvildeprospectos.ui.prospectos

import com.example.capturadigitalmvildeprospectos.data.repository.ProspectoRepository
import com.example.capturadigitalmvildeprospectos.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroProspectoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ProspectoRepository
    private lateinit var viewModel: RegistroProspectoViewModel

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        viewModel = RegistroProspectoViewModel(repository)
    }

    @Test
    fun `cuando nombre esta vacio muestra error y bloquea guardado`() = runTest {
        viewModel.onNombreChanged("   ")
        viewModel.onEmailChanged("gabriel@duocuc.cl")
        viewModel.onTelefonoChanged("+56912345678")

        viewModel.guardarProspecto()

        val state = viewModel.state.value
        assertEquals("El nombre es obligatorio", state.errorNombre)
        assertFalse(state.registroExitoso)
        coVerify(exactly = 0) {
            repository.guardarProspectoLocal(any(), any(), any(), any(), any(), any(), any(), any())
        }
    }

    @Test
    fun `cuando email es invalido muestra error de formato`() = runTest {
        viewModel.onNombreChanged("Gabriel Gonzalez")
        viewModel.onEmailChanged("correo-sin-arroba.cl")
        viewModel.onTelefonoChanged("912345678")

        viewModel.guardarProspecto()

        val state = viewModel.state.value
        assertEquals("Ingrese un correo válido (ej: usuario@dominio.cl)", state.errorEmail)
        assertFalse(state.registroExitoso)
    }

    @Test
    fun `cuando telefono chileno es invalido muestra error`() = runTest {
        viewModel.onNombreChanged("Mauro Santiago")
        viewModel.onEmailChanged("mauro@duocuc.cl")
        viewModel.onTelefonoChanged("12345")

        viewModel.guardarProspecto()

        val state = viewModel.state.value
        assertEquals("Teléfono inválido. Use formato +56912345678 o 912345678", state.errorTelefono)
        assertFalse(state.registroExitoso)
    }

    @Test
    fun `al modificar campos se limpian los mensajes de error previos`() {
        viewModel.guardarProspecto() // Genera errores
        viewModel.onNombreChanged("Nuevo Nombre")
        viewModel.onEmailChanged("nuevo@test.cl")
        viewModel.onTelefonoChanged("+56987654321")

        val state = viewModel.state.value
        assertNull(state.errorNombre)
        assertNull(state.errorEmail)
        assertNull(state.errorTelefono)
    }

    @Test
    fun `cuando datos son validos guarda en repositorio y reinicia formulario`() = runTest {
        coEvery {
            repository.guardarProspectoLocal(any(), any(), any(), any(), any(), any(), any(), any())
        } returns Unit

        viewModel.onNombreChanged("Carlos Mendoza")
        viewModel.onEmailChanged("carlos@empresa.cl")
        viewModel.onTelefonoChanged("+56987654321")
        viewModel.onObservacionesChanged("Interesado en vespertino")

        viewModel.guardarProspecto()

        val state = viewModel.state.value
        assertTrue(state.registroExitoso)
        assertEquals("", state.nombre)
        assertEquals("", state.email)
        assertEquals("", state.telefono)

        coVerify(exactly = 1) {
            repository.guardarProspectoLocal(
                nombre = "Carlos Mendoza",
                email = "carlos@empresa.cl",
                telefono = "+56987654321",
                nivelEducativo = any(),
                cursoInteres = any(),
                modalidad = any(),
                canalContacto = any(),
                observaciones = "Interesado en vespertino"
            )
        }
    }
}