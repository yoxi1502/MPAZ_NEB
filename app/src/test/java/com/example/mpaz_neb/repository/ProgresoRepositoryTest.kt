package com.example.mpaz_neb.repository

import com.example.mpaz_neb.data.local.ResultadoLocalDao
import com.example.mpaz_neb.data.local.ResultadoLocalEntity
import com.example.mpaz_neb.model.ResultadoActividad
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * Prueba la persistencia local con Room: el DAO se simula con MockK,
 * así se prueba la lógica del repositorio sin un dispositivo Android.
 */
class ProgresoRepositoryTest {

    private val dao = mockk<ResultadoLocalDao>()
    private lateinit var repository: ProgresoRepository

    @Before
    fun preparar() {
        every { dao.ultimoDelModulo("LECTURA") } returns
                flowOf(ResultadoLocalEntity(id = 3, modulo = "LECTURA", aciertos = 2, total = 3, fecha = 9_000L))
        every { dao.ultimoDelModulo("MATEMATICA") } returns flowOf(null)
        every { dao.contar() } returns flowOf(3)
        coEvery { dao.insertar(any()) } returns 4L
        repository = ProgresoRepository(dao) { 12_345L }
    }

    @Test
    fun `el progreso combina el ultimo intento de cada modulo y la cantidad guardada`() = runTest {
        val progreso = repository.progreso.first()

        assertEquals(ResultadoActividad(2, 3, 9_000L), progreso.lectura)
        assertNull(progreso.matematica)
        assertEquals(3, progreso.intentosLocales)
        assertEquals(false, progreso.cargando)
    }

    @Test
    fun `guardar lectura inserta una fila con el modulo y la fecha`() = runTest {
        repository.guardarLectura(aciertos = 3, total = 3)

        coVerify {
            dao.insertar(ResultadoLocalEntity(modulo = "LECTURA", aciertos = 3, total = 3, fecha = 12_345L))
        }
    }

    @Test
    fun `guardar matematica inserta una fila del modulo matematica`() = runTest {
        repository.guardarMatematica(aciertos = 1, total = 3)

        coVerify {
            dao.insertar(ResultadoLocalEntity(modulo = "MATEMATICA", aciertos = 1, total = 3, fecha = 12_345L))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `un resultado fuera de rango no se guarda`() = runTest {
        repository.guardarLectura(aciertos = 4, total = 3)
    }

    @Test
    fun `borrar resultados locales devuelve cuantos se eliminaron`() = runTest {
        coEvery { dao.borrarTodo() } returns 3

        assertEquals(3, repository.borrarResultadosLocales())
    }
}
