package com.example.mpaz_neb.viewmodel

import com.example.mpaz_neb.data.model.RecuperacionDto
import com.example.mpaz_neb.data.remote.ErrorServidor
import com.example.mpaz_neb.model.PasoRecuperacion
import com.example.mpaz_neb.model.PerfilUsuario
import com.example.mpaz_neb.model.Rol
import com.example.mpaz_neb.model.UsuarioSesion
import com.example.mpaz_neb.repository.UsuarioRepository
import com.example.mpaz_neb.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Prueba los formularios de la cuenta propia: registro, recuperación de contraseña,
 * "Mi perfil" y que el login entregue el rol correcto. El repositorio está simulado con MockK.
 */
class CuentaPropiaViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>(relaxUnitFun = true)
    private val asistente = UsuarioSesion(1, "Asistente Aula A", PerfilUsuario.ASISTENTE, 1_000L, "asistente@mpaz.cl")

    // ---- Login: cada rol va a su pantalla ----

    @Test
    fun `login del administrador entrega su rol para navegar a gestion de cuentas`() {
        val admin = UsuarioSesion(3, "Administrador MPAZ", PerfilUsuario.ADMINISTRADOR, 0L, "admin@mpaz.cl")
        coEvery { repository.iniciarSesion("admin@mpaz.cl", "Admin123") } returns admin
        val viewModel = TeacherLoginViewModel(repository)
        viewModel.actualizarCorreo("admin@mpaz.cl")
        viewModel.actualizarClave("Admin123")
        var destino: String? = null

        viewModel.ingresar { usuario -> destino = usuario.rol.rutaInicio }

        assertEquals(Rol.RUTA_GESTION_CUENTAS, destino)
    }

    // ---- Registro ----

    @Test
    fun `registro con campos invalidos muestra un error por campo y no llama al servidor`() {
        val viewModel = RegistroViewModel(repository)
        viewModel.actualizarAlias("A")
        viewModel.actualizarCorreo("correo-malo")
        viewModel.actualizarClave("abcdef")
        viewModel.actualizarConfirmacion("otra")

        viewModel.registrar()

        val estado = viewModel.uiState.value
        assertNotNull(estado.errorAlias)
        assertNotNull(estado.errorCorreo)
        assertEquals("Usa letras y números en la contraseña.", estado.errorClave)
        assertEquals("Las contraseñas no coinciden.", estado.errorConfirmacion)
        coVerify(exactly = 0) { repository.registrar(any(), any(), any()) }
    }

    @Test
    fun `registro valido queda registrado y limpia las claves`() {
        val viewModel = registroCompleto()

        viewModel.registrar()

        val estado = viewModel.uiState.value
        assertTrue(estado.registrada)
        assertFalse(estado.enviando)
        assertEquals("", estado.clave)
        coVerify { repository.registrar("Asistente Aula B", "nueva@mpaz.cl", "Clave123") }
    }

    @Test
    fun `registro con correo repetido muestra el mensaje del servidor`() {
        coEvery { repository.registrar(any(), any(), any()) } throws
                ErrorServidor("Ya existe una cuenta con ese correo.", 409)
        val viewModel = registroCompleto()

        viewModel.registrar()

        assertEquals("Ya existe una cuenta con ese correo.", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.registrada)

        // Al corregir el correo desaparece el error general
        viewModel.actualizarCorreo("otra@mpaz.cl")
        assertNull(viewModel.uiState.value.errorGeneral)
    }

    // ---- Recuperar contraseña ----

    @Test
    fun `pedir codigo con correo valido pasa al segundo paso con el codigo de la demostracion`() {
        coEvery { repository.solicitarRecuperacion("asistente@mpaz.cl") } returns
                RecuperacionDto("Se generó un código.", "123456")
        val viewModel = RecuperarClaveViewModel(repository)
        viewModel.actualizarCorreo("asistente@mpaz.cl")

        viewModel.solicitarCodigo()

        val estado = viewModel.uiState.value
        assertEquals(PasoRecuperacion.RESTABLECER, estado.paso)
        assertEquals("123456", estado.codigoDemo)
    }

    @Test
    fun `pedir codigo con correo invalido no llama al servidor`() {
        val viewModel = RecuperarClaveViewModel(repository)
        viewModel.actualizarCorreo("asistente@")

        viewModel.solicitarCodigo()

        assertNotNull(viewModel.uiState.value.errorCorreo)
        assertEquals(PasoRecuperacion.PEDIR_CODIGO, viewModel.uiState.value.paso)
        coVerify(exactly = 0) { repository.solicitarRecuperacion(any()) }
    }

    @Test
    fun `el codigo solo acepta seis digitos`() {
        val viewModel = RecuperarClaveViewModel(repository)

        viewModel.actualizarCodigo("12a34-5678")

        assertEquals("123456", viewModel.uiState.value.codigo)
    }

    @Test
    fun `restablecer valido termina el flujo con el mensaje del servidor`() {
        coEvery { repository.restablecerClave("asistente@mpaz.cl", "123456", "Nueva123") } returns
                "Tu contraseña se cambió."
        val viewModel = RecuperarClaveViewModel(repository)
        viewModel.actualizarCorreo("asistente@mpaz.cl")
        viewModel.actualizarCodigo("123456")
        viewModel.actualizarClaveNueva("Nueva123")
        viewModel.actualizarConfirmacion("Nueva123")

        viewModel.restablecer()

        assertTrue(viewModel.uiState.value.terminado)
        assertEquals("Tu contraseña se cambió.", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `restablecer con codigo vencido muestra el error y permite pedir otro`() {
        coEvery { repository.restablecerClave(any(), any(), any()) } throws
                ErrorServidor("El código no es válido o ya venció. Pide uno nuevo.", 409)
        val viewModel = RecuperarClaveViewModel(repository)
        viewModel.actualizarCorreo("asistente@mpaz.cl")
        viewModel.actualizarCodigo("123456")
        viewModel.actualizarClaveNueva("Nueva123")
        viewModel.actualizarConfirmacion("Nueva123")

        viewModel.restablecer()
        assertEquals("El código no es válido o ya venció. Pide uno nuevo.", viewModel.uiState.value.errorGeneral)

        viewModel.volverAPedirCodigo()
        assertEquals(PasoRecuperacion.PEDIR_CODIGO, viewModel.uiState.value.paso)
        assertEquals("", viewModel.uiState.value.codigo)
    }

    @Test
    fun `restablecer con campos invalidos no llama al servidor`() {
        val viewModel = RecuperarClaveViewModel(repository)
        viewModel.actualizarCodigo("12")
        viewModel.actualizarClaveNueva("Nueva123")
        viewModel.actualizarConfirmacion("Nueva124")

        viewModel.restablecer()

        assertNotNull(viewModel.uiState.value.errorCodigo)
        assertNotNull(viewModel.uiState.value.errorConfirmacion)
        coVerify(exactly = 0) { repository.restablecerClave(any(), any(), any()) }
    }

    // ---- Mi perfil ----

    @Test
    fun `mi perfil carga los datos del usuario con sesion`() {
        every { repository.usuarioActual } returns flowOf(asistente)

        val viewModel = PerfilViewModel(repository)

        assertEquals("Asistente Aula A", viewModel.uiState.value.alias)
        assertEquals("asistente@mpaz.cl", viewModel.uiState.value.correo)
        assertSame(PerfilUsuario.ASISTENTE, viewModel.uiState.value.perfil)
    }

    @Test
    fun `cambiar solo el nombre no envia contrasenas`() {
        every { repository.usuarioActual } returns flowOf(asistente)
        coEvery { repository.actualizarPerfil(asistente, "Asistente Aula Z", null, null) } returns
                asistente.copy(alias = "Asistente Aula Z")
        val viewModel = PerfilViewModel(repository)
        viewModel.actualizarAlias("Asistente Aula Z")

        viewModel.guardar()

        assertEquals("Datos actualizados.", viewModel.uiState.value.mensaje)
        assertEquals("Asistente Aula Z", viewModel.uiState.value.alias)
    }

    @Test
    fun `cambiar la contrasena exige la actual y la confirmacion`() {
        every { repository.usuarioActual } returns flowOf(asistente)
        val viewModel = PerfilViewModel(repository)
        viewModel.actualizarClaveNueva("Nueva123")

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertEquals("Escribe tu contraseña actual.", estado.errorClaveActual)
        assertEquals("Repite la contraseña.", estado.errorConfirmacion)
        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `cambiar la contrasena con la actual incorrecta muestra el error del servidor`() {
        every { repository.usuarioActual } returns flowOf(asistente)
        coEvery { repository.actualizarPerfil(any(), any(), "mala123", "Nueva123") } throws
                ErrorServidor("La contraseña actual no es correcta.", 409)
        val viewModel = PerfilViewModel(repository)
        viewModel.actualizarClaveActual("mala123")
        viewModel.actualizarClaveNueva("Nueva123")
        viewModel.actualizarConfirmacion("Nueva123")

        viewModel.guardar()

        assertEquals("La contraseña actual no es correcta.", viewModel.uiState.value.errorGeneral)
        assertFalse(viewModel.uiState.value.guardando)
    }

    @Test
    fun `cambiar la contrasena correctamente limpia los campos`() {
        every { repository.usuarioActual } returns flowOf(asistente)
        coEvery { repository.actualizarPerfil(asistente, "Asistente Aula A", "Asistente123", "Nueva123") } returns asistente
        val viewModel = PerfilViewModel(repository)
        viewModel.actualizarClaveActual("Asistente123")
        viewModel.actualizarClaveNueva("Nueva123")
        viewModel.actualizarConfirmacion("Nueva123")

        viewModel.guardar()

        val estado = viewModel.uiState.value
        assertEquals("Datos y contraseña actualizados.", estado.mensaje)
        assertEquals("", estado.claveActual)
        assertEquals("", estado.claveNueva)
    }

    private fun registroCompleto() = RegistroViewModel(repository).apply {
        actualizarAlias("Asistente Aula B")
        actualizarCorreo("nueva@mpaz.cl")
        actualizarClave("Clave123")
        actualizarConfirmacion("Clave123")
    }
}
