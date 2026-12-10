package com.example.mpaz_neb.viewmodel

import com.example.mpaz_neb.model.ProgresoUiState
import com.example.mpaz_neb.repository.ProgresoRepository
import com.example.mpaz_neb.repository.SesionAulaRepository
import com.example.mpaz_neb.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Prueba la parte local (Room) de la pantalla de resultados: cantidad y borrado con confirmación. */
class ProgresoLocalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val progresoRepository = mockk<ProgresoRepository>()
    private val sesionRepository = mockk<SesionAulaRepository>()
    private lateinit var viewModel: ProgresoViewModel

    @Before
    fun preparar() {
        every { progresoRepository.progreso } returns flowOf(ProgresoUiState(intentosLocales = 5, cargando = false))
        coEvery { sesionRepository.listar(null) } returns emptyList()
        viewModel = ProgresoViewModel(progresoRepository, sesionRepository)
    }

    @Test
    fun `muestra cuantos intentos hay guardados en el dispositivo`() {
        assertEquals(5, viewModel.uiState.value.intentosLocales)
    }

    @Test
    fun `borrar resultados locales pide confirmacion y avisa cuantos se borraron`() {
        coEvery { progresoRepository.borrarResultadosLocales() } returns 5

        viewModel.pedirBorrarResultadosLocales()
        assertTrue(viewModel.uiState.value.confirmandoBorradoLocal)

        viewModel.confirmarBorrarResultadosLocales()

        assertFalse(viewModel.uiState.value.confirmandoBorradoLocal)
        assertEquals("Se borraron 5 resultado(s) de este dispositivo.", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `cancelar el borrado no toca la base local`() {
        viewModel.pedirBorrarResultadosLocales()
        viewModel.cancelarBorrarResultadosLocales()

        assertFalse(viewModel.uiState.value.confirmandoBorradoLocal)
        coVerify(exactly = 0) { progresoRepository.borrarResultadosLocales() }
    }

    @Test
    fun `si falla el borrado se avisa`() {
        coEvery { progresoRepository.borrarResultadosLocales() } throws IllegalStateException("Room")

        viewModel.confirmarBorrarResultadosLocales()

        assertEquals("No se pudieron borrar los resultados locales.", viewModel.uiState.value.mensaje)
    }
}
