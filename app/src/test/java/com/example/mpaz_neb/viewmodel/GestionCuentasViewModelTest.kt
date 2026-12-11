package com.example.mpaz_neb.viewmodel

import com.example.mpaz_neb.data.remote.ErrorServidor
import com.example.mpaz_neb.model.CuentaUsuario
import com.example.mpaz_neb.model.PerfilUsuario
import com.example.mpaz_neb.repository.CuentasRepository
import com.example.mpaz_neb.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Prueba la gestión de cuentas del Administrador (GET, POST, PUT y DELETE simulados). */
class GestionCuentasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<CuentasRepository>(relaxUnitFun = true)
    private val admin = CuentaUsuario(1, "Administrador MPAZ", "admin@mpaz.cl", PerfilUsuario.ADMINISTRADOR, true)
    private val pendiente = CuentaUsuario(4, "Asistente Nueva", "nueva@mpaz.cl", PerfilUsuario.ASISTENTE, false)
    private lateinit var viewModel: GestionCuentasViewModel

    @Before
    fun preparar() {
        coEvery { repository.listar() } returns listOf(admin, pendiente)
        viewModel = GestionCuentasViewModel(repository)
    }

    @Test
    fun `al abrir lista las cuentas con las pendientes primero`() {
        val estado = viewModel.uiState.value

        assertEquals(2, estado.cuentas.size)
        assertEquals(1, estado.pendientes)
        assertEquals(pendiente, estado.cuentasOrdenadas.first())
        assertFalse(estado.cargando)
    }

    @Test
    fun `si el servidor no responde se muestra el error`() {
        coEvery { repository.listar() } throws ErrorServidor("No hay conexión con el servidor.")

        viewModel.cargar()

        assertEquals("No hay conexión con el servidor.", viewModel.uiState.value.error)
    }

    @Test
    fun `activar una cuenta pendiente reemplaza la cuenta y avisa`() {
        coEvery { repository.cambiarEstado(pendiente, true) } returns pendiente.copy(activa = true)

        viewModel.cambiarEstado(pendiente, true)

        val estado = viewModel.uiState.value
        assertEquals(0, estado.pendientes)
        assertEquals("Cuenta de Asistente Nueva activada.", estado.mensaje)
        assertNull(estado.procesandoId)
    }

    @Test
    fun `eliminar pide confirmacion y luego quita la cuenta`() {
        viewModel.pedirEliminar(pendiente)
        assertEquals(pendiente, viewModel.uiState.value.cuentaAEliminar)

        viewModel.confirmarEliminar()

        assertEquals(listOf(admin), viewModel.uiState.value.cuentas)
        coVerify { repository.eliminar(4) }
    }

    @Test
    fun `eliminar al ultimo administrador muestra la regla del servidor`() {
        coEvery { repository.eliminar(1) } throws ErrorServidor("Debe quedar al menos un administrador activo.", 409)
        viewModel.pedirEliminar(admin)

        viewModel.confirmarEliminar()

        assertEquals("Debe quedar al menos un administrador activo.", viewModel.uiState.value.mensaje)
        assertEquals(2, viewModel.uiState.value.cuentas.size)
    }

    @Test
    fun `cancelar la eliminacion no llama al servidor`() {
        viewModel.pedirEliminar(pendiente)
        viewModel.cancelarEliminar()

        assertNull(viewModel.uiState.value.cuentaAEliminar)
        coVerify(exactly = 0) { repository.eliminar(any()) }
    }

    @Test
    fun `crear cuenta valida la agrega y cierra el formulario`() {
        val nueva = CuentaUsuario(5, "Docente Dos", "docente2@mpaz.cl", PerfilUsuario.DOCENTE_UTP, true)
        coEvery { repository.crear("Docente Dos", "docente2@mpaz.cl", "Docente456", PerfilUsuario.DOCENTE_UTP) } returns nueva
        viewModel.abrirFormulario()
        viewModel.actualizarAlias("Docente Dos")
        viewModel.actualizarCorreo("docente2@mpaz.cl")
        viewModel.actualizarClave("Docente456")
        viewModel.actualizarPerfil(PerfilUsuario.DOCENTE_UTP)

        viewModel.crearCuenta()

        val estado = viewModel.uiState.value
        assertFalse(estado.formularioAbierto)
        assertTrue(nueva in estado.cuentas)
        assertEquals("Cuenta de Docente Dos creada.", estado.mensaje)
    }

    @Test
    fun `crear cuenta con datos invalidos muestra errores por campo`() {
        viewModel.abrirFormulario()
        viewModel.actualizarAlias("")
        viewModel.actualizarCorreo("sin-arroba")
        viewModel.actualizarClave("123")

        viewModel.crearCuenta()

        val estado = viewModel.uiState.value
        assertNotNull(estado.errorAlias)
        assertNotNull(estado.errorCorreo)
        assertNotNull(estado.errorClave)
        assertTrue(estado.formularioAbierto)
        coVerify(exactly = 0) { repository.crear(any(), any(), any(), any()) }
    }

    @Test
    fun `crear cuenta con correo repetido muestra el error en el campo correo`() {
        coEvery { repository.crear(any(), any(), any(), any()) } throws
                ErrorServidor("Ya existe una cuenta con ese correo.", 409)
        viewModel.abrirFormulario()
        viewModel.actualizarAlias("Asistente B")
        viewModel.actualizarCorreo("asistente@mpaz.cl")
        viewModel.actualizarClave("Clave123")

        viewModel.crearCuenta()

        assertEquals("Ya existe una cuenta con ese correo.", viewModel.uiState.value.errorCorreo)
        assertTrue(viewModel.uiState.value.formularioAbierto)
    }

    @Test
    fun `limpiar mensaje y cerrar formulario`() {
        viewModel.abrirFormulario()
        viewModel.cerrarFormulario()
        viewModel.limpiarMensaje()

        assertFalse(viewModel.uiState.value.formularioAbierto)
        assertNull(viewModel.uiState.value.mensaje)
    }
}
