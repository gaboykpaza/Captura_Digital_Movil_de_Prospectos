package com.example.capturadigitalmvildeprospectos.ui.prospectos

import android.content.Context
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import app.cash.turbine.test
import com.example.capturadigitalmvildeprospectos.data.local.ProspectoEntity
import com.example.capturadigitalmvildeprospectos.data.repository.ProspectoRepository
import com.example.capturadigitalmvildeprospectos.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListaProspectosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ProspectoRepository
    private lateinit var context: Context
    private lateinit var workManager: WorkManager

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        context = mockk(relaxed = true)
        workManager = mockk(relaxed = true)

        mockkStatic(WorkManager::class)
        every { WorkManager.getInstance(any()) } returns workManager
        coEvery { repository.sincronizarPendientes() } returns true
    }

    @After
    fun tearDown() {
        unmockkStatic(WorkManager::class)
    }

    @Test
    fun `al iniciar ejecuta sincronizacion y expone prospectos del repositorio`() = runTest {
        val prospectosFake = listOf(
            ProspectoEntity(1L, "Maria Lopez", "maria@duocuc.cl", "988776655", "Superior", "Android", "Presencial", "WhatsApp", sincronizado = true)
        )
        every { repository.obtenerProspectos() } returns flowOf(prospectosFake)

        val viewModel = ListaProspectosViewModel(repository, context)

        viewModel.prospectos.test {
            val lista = awaitItem()
            assertEquals(1, lista.size)
            assertEquals("Maria Lopez", lista[0].nombre)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(atLeast = 1) { repository.sincronizarPendientes() }
        verify(atLeast = 1) { workManager.enqueue(any<OneTimeWorkRequest>()) }
    }
}