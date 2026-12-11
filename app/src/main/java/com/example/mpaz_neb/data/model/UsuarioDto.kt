package com.example.mpaz_neb.data.model

import com.example.mpaz_neb.model.CuentaUsuario
import com.example.mpaz_neb.model.PerfilUsuario
import com.example.mpaz_neb.model.UsuarioSesion

/** Cuerpo del POST /api/auth/login. */
data class LoginDto(
    val correo: String,
    val clave: String
)

/** Cuenta que responde ms-usuarios. Nunca trae la contraseña ni su hash. */
data class UsuarioDto(
    val id: Long,
    val alias: String,
    val correo: String,
    val perfil: PerfilUsuario,
    val activa: Boolean,
    val ultimoAcceso: String?       // Fecha ISO-8601
)

fun UsuarioDto.aUsuarioSesion(): UsuarioSesion = UsuarioSesion(
    id = id,
    alias = alias,
    perfil = perfil,
    ultimoAcceso = isoAMilis(ultimoAcceso) ?: System.currentTimeMillis(),
    correo = correo
)

fun UsuarioDto.aCuenta(): CuentaUsuario = CuentaUsuario(
    id = id,
    alias = alias,
    correo = correo,
    perfil = perfil,
    activa = activa
)

/** POST /api/auth/registro: la cuenta nace como asistente pendiente de activación. */
data class RegistroDto(
    val alias: String,
    val correo: String,
    val clave: String
)

/** POST /api/auth/recuperar */
data class RecuperarClaveDto(val correo: String)

/** Respuesta de /api/auth/recuperar: en la demostración el código llega en codigoDemo. */
data class RecuperacionDto(
    val mensaje: String,
    val codigoDemo: String?
)

/** POST /api/auth/restablecer */
data class RestablecerClaveDto(
    val correo: String,
    val codigo: String,
    val claveNueva: String
)

/** Respuesta simple con un mensaje del servidor. */
data class MensajeDto(val mensaje: String)

/** PUT /api/usuarios/{id}/perfil: claveActual y claveNueva solo si cambia la contraseña. */
data class PerfilDto(
    val alias: String,
    val claveActual: String? = null,
    val claveNueva: String? = null
)

/** POST /api/usuarios (Administrador). */
data class NuevaCuentaDto(
    val alias: String,
    val correo: String,
    val clave: String,
    val perfil: PerfilUsuario
)

/** PUT /api/usuarios/{id} (Administrador): la clave es opcional. */
data class EditarCuentaDto(
    val alias: String,
    val perfil: PerfilUsuario,
    val activa: Boolean,
    val clave: String? = null
)
