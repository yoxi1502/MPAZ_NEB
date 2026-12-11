package com.example.mpaz_neb

import com.example.mpaz_neb.validacion.Validadores
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Prueba las validaciones de los formularios de cuenta: registro, recuperación y perfil. */
class ValidadoresCuentasTest {

    @Test
    fun `alias valido y sus errores`() {
        assertNull(Validadores.validarAlias("Asistente Aula B"))
        assertEquals("Escribe tu nombre.", Validadores.validarAlias("   "))
        assertEquals("El nombre debe tener al menos 3 caracteres.", Validadores.validarAlias("Al"))
        assertEquals("Máximo 60 caracteres.", Validadores.validarAlias("a".repeat(61)))
        assertEquals(
            "No incluyas RUT ni otros datos personales reales.",
            Validadores.validarAlias("Ana 12.345.678-9")
        )
    }

    @Test
    fun `la clave nueva exige largo y letras con numeros`() {
        assertNull(Validadores.validarClaveNueva("Clave123"))
        assertEquals("Escribe una contraseña.", Validadores.validarClaveNueva(""))
        assertEquals("La contraseña debe tener al menos 6 caracteres.", Validadores.validarClaveNueva("ab1"))
        assertEquals("Usa letras y números en la contraseña.", Validadores.validarClaveNueva("soloLetras"))
        assertEquals("Usa letras y números en la contraseña.", Validadores.validarClaveNueva("12345678"))
        assertEquals("Máximo 60 caracteres.", Validadores.validarClaveNueva("a1".repeat(31)))
    }

    @Test
    fun `la confirmacion debe coincidir`() {
        assertNull(Validadores.validarConfirmacion("Clave123", "Clave123"))
        assertEquals("Repite la contraseña.", Validadores.validarConfirmacion("Clave123", ""))
        assertEquals("Las contraseñas no coinciden.", Validadores.validarConfirmacion("Clave123", "Clave124"))
    }

    @Test
    fun `el codigo de recuperacion tiene seis digitos`() {
        assertNull(Validadores.validarCodigoRecuperacion(" 123456 "))
        assertEquals("Escribe el código de 6 dígitos.", Validadores.validarCodigoRecuperacion(""))
        assertEquals("El código tiene 6 dígitos.", Validadores.validarCodigoRecuperacion("12345"))
        assertEquals("El código tiene 6 dígitos.", Validadores.validarCodigoRecuperacion("12a456"))
    }
}
