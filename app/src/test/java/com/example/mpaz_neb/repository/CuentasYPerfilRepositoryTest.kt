package com.example.mpaz_neb.repository

import com.example.mpaz_neb.data.local.UsuarioSesionStore
import com.example.mpaz_neb.data.model.EditarCuentaDto
import com.example.mpaz_neb.data.model.MensajeDto
import com.example.mpaz_neb.data.model.NuevaCuentaDto
import com.example.mpaz_neb.data.model.PerfilDto
import com.example.mpaz_neb.data.model.RecuperacionDto
import com.example.mpaz_neb.data.model.RecuperarClaveDto
import com.example.mpaz_neb.data.model.RegistroDto
import com.example.mpaz_neb.data.model.RestablecerClaveDto
import com.example.mpaz_neb.data.model.UsuarioDto
import com.example.mpaz_neb.data.remote.ErrorServidor
import com.example.mpaz_neb.data.remote.UsuariosApi
import com.example.mpaz_neb.model.CuentaUsuario
import com.example.mpaz_neb.model.PerfilUsuario
import com.example.mpaz_neb.model.UsuarioSesion
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/** Prueba los repositorios de cuenta propia y de gestión de cuentas con ms-usuarios simulado. */
class CuentasYPerfilRepositoryTest {

    private val api = mockk<UsuariosApi>()
    private val local = mockk<UsuarioSesionStore>(relaxed = true)
    private lateinit var usuarios: UsuarioRepository
    private lateinit var cuentas: CuentasRepository

    private val dtoAsistente = UsuarioDto(1, "Asistente Aula A", "asistente@mpaz.cl", PerfilUsuario.ASISTENTE, true, null)

    @Before
    fun preparar() {
        every { local.usuario } returns flowOf(null)
        usuarios = UsuarioRepository(local, api)
        cuentas = CuentasRepository(api)
    }

    @Test
    fun `registrar envia los datos limpios a ms-usuarios`() = runTest {
        coEvery { api.registrar(RegistroDto("Ana", "ana@mpaz.cl", "Clave123")) } returns
                dtoAsistente.copy(id = 9, alias = "Ana", correo = "ana@mpaz.cl", activa = false)

        usuarios.registrar(" Ana ", " ana@mpaz.cl ", "Clave123")

        coVerify { api.registrar(RegistroDto("Ana", "ana@mpaz.cl", "Clave123")) }
    }

    @Test
    fun `registrar con correo repetido entrega el mensaje del servidor`() = runTest {
        val cuerpo = """{"estado":409,"mensaje":"Ya existe una cuenta con ese correo."}"""
        coEvery { api.registrar(any()) } throws HttpException(Response.error<Any>(409, cuerpo.toResponseBody()))

        try {
            usuarios.registrar("Ana", "asistente@mpaz.cl", "Clave123")
            fail("Debía lanzar ErrorServidor")
        } catch (e: ErrorServidor) {
            assertEquals("Ya existe una cuenta con ese correo.", e.message)
            assertEquals(409, e.codigoHttp)
        }
    }

    @Test
    fun `recuperar y restablecer la contrasena`() = runTest {
        coEvery { api.recuperarClave(RecuperarClaveDto("asistente@mpaz.cl")) } returns RecuperacionDto("Listo", "123456")
        coEvery { api.restablecerClave(RestablecerClaveDto("asistente@mpaz.cl", "123456", "Nueva123")) } returns
                MensajeDto("Tu contraseña se cambió.")

        val recuperacion = usuarios.solicitarRecuperacion(" asistente@mpaz.cl ")
        val mensaje = usuarios.restablecerClave("asistente@mpaz.cl", " 123456 ", "Nueva123")

        assertEquals("123456", recuperacion.codigoDemo)
        assertEquals("Tu contraseña se cambió.", mensaje)
    }

    @Test
    fun `actualizar perfil guarda el nombre nuevo en el dispositivo y conserva el ultimo acceso`() = runTest {
        val sesion = UsuarioSesion(1, "Asistente Aula A", PerfilUsuario.ASISTENTE, 5_000L, "asistente@mpaz.cl")
        coEvery { api.actualizarPerfil(1, PerfilDto("Asistente Z", null, null)) } returns dtoAsistente.copy(alias = "Asistente Z")

        val actualizado = usuarios.actualizarPerfil(sesion, " Asistente Z ")

        assertEquals("Asistente Z", actualizado.alias)
        assertEquals(5_000L, actualizado.ultimoAcceso)
        coVerify { local.guardar(actualizado) }
    }

    @Test
    fun `gestion de cuentas lista crea cambia estado y perfil`() = runTest {
        coEvery { api.listar() } returns listOf(dtoAsistente)
        coEvery { api.crear(NuevaCuentaDto("Docente Dos", "d2@mpaz.cl", "Docente456", PerfilUsuario.DOCENTE_UTP)) } returns
                UsuarioDto(2, "Docente Dos", "d2@mpaz.cl", PerfilUsuario.DOCENTE_UTP, true, null)
        coEvery { api.actualizar(1, EditarCuentaDto("Asistente Aula A", PerfilUsuario.ASISTENTE, false)) } returns
                dtoAsistente.copy(activa = false)
        coEvery { api.actualizar(1, EditarCuentaDto("Asistente Aula A", PerfilUsuario.DOCENTE_UTP, true)) } returns
                dtoAsistente.copy(perfil = PerfilUsuario.DOCENTE_UTP)
        val cuenta = CuentaUsuario(1, "Asistente Aula A", "asistente@mpaz.cl", PerfilUsuario.ASISTENTE, true)

        assertEquals(listOf(cuenta), cuentas.listar())
        assertEquals(PerfilUsuario.DOCENTE_UTP, cuentas.crear(" Docente Dos ", "d2@mpaz.cl", "Docente456", PerfilUsuario.DOCENTE_UTP).perfil)
        assertFalse(cuentas.cambiarEstado(cuenta, false).activa)
        assertEquals(PerfilUsuario.DOCENTE_UTP, cuentas.cambiarPerfil(cuenta, PerfilUsuario.DOCENTE_UTP).perfil)
    }

    @Test
    fun `eliminar al ultimo administrador entrega la regla del servidor`() = runTest {
        val cuerpo = """{"estado":409,"mensaje":"Debe quedar al menos un administrador activo."}"""
        coEvery { api.eliminar(1) } returns Response.error(409, cuerpo.toResponseBody())

        try {
            cuentas.eliminar(1)
            fail("Debía lanzar ErrorServidor")
        } catch (e: ErrorServidor) {
            assertEquals("Debe quedar al menos un administrador activo.", e.message)
        }
    }

    @Test
    fun `eliminar una cuenta responde sin error`() = runTest {
        coEvery { api.eliminar(4) } returns Response.success(204, Unit)

        cuentas.eliminar(4)

        coVerify { api.eliminar(4) }
    }
}
