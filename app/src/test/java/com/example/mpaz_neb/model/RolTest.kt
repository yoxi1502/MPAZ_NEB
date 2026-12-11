package com.example.mpaz_neb.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueba la jerarquía de roles: cada subclase de Rol responde distinto
 * a los mismos métodos (polimorfismo) y todas heredan puede().
 */
class RolTest {

    @Test
    fun `hay cuatro roles con privilegios distintos`() {
        val roles = Rol.todos

        assertEquals(4, roles.size)
        // Ningún par de roles tiene exactamente los mismos permisos
        val conjuntos = roles.map { rol -> Permiso.entries.filter { rol.puede(it) }.toSet() }
        assertEquals(4, conjuntos.toSet().size)
    }

    @Test
    fun `cada perfil del servidor se convierte en su objeto de rol`() {
        assertSame(Rol.Administrador, Rol.de(PerfilUsuario.ADMINISTRADOR))
        assertSame(Rol.DocenteUtp, Rol.de(PerfilUsuario.DOCENTE_UTP))
        assertSame(Rol.Asistente, Rol.de(PerfilUsuario.ASISTENTE))
    }

    @Test
    fun `solo el administrador gestiona cuentas y solo la UTP gestiona el catalogo`() {
        assertTrue(Rol.Administrador.puede(Permiso.GESTIONAR_CUENTAS))
        assertFalse(Rol.DocenteUtp.puede(Permiso.GESTIONAR_CUENTAS))
        assertFalse(Rol.Asistente.puede(Permiso.GESTIONAR_CUENTAS))

        assertTrue(Rol.DocenteUtp.puede(Permiso.GESTIONAR_CATALOGO))
        assertFalse(Rol.Asistente.puede(Permiso.GESTIONAR_CATALOGO))
        assertFalse(Rol.Administrador.puede(Permiso.GESTIONAR_CATALOGO))
    }

    @Test
    fun `el estudiante solo responde actividades y no es personal`() {
        assertTrue(Rol.Estudiante.puede(Permiso.RESPONDER_ACTIVIDADES))
        assertFalse(Rol.Estudiante.puede(Permiso.VER_RESULTADOS))
        assertFalse(Rol.Estudiante.esPersonal)
        assertTrue(Rol.Asistente.esPersonal)
    }

    @Test
    fun `polimorfismo cada rol tiene su propia pantalla de inicio y descripcion`() {
        assertEquals(Rol.RUTA_GESTION_CUENTAS, Rol.Administrador.rutaInicio)
        assertEquals(Rol.RUTA_ASIGNAR, Rol.Asistente.rutaInicio)
        assertEquals(Rol.RUTA_ASIGNAR, Rol.DocenteUtp.rutaInicio)
        assertEquals(Rol.RUTA_CODIGO_ESTUDIANTE, Rol.Estudiante.rutaInicio)

        val descripciones = Rol.todos.map { it.descripcion() }
        assertEquals(4, descripciones.toSet().size)
    }

    @Test
    fun `el usuario con sesion expone su rol`() {
        val usuario = UsuarioSesion(1, "Docente UTP", PerfilUsuario.DOCENTE_UTP, 0L, "utp@mpaz.cl")

        assertSame(Rol.DocenteUtp, usuario.rol)
    }
}
