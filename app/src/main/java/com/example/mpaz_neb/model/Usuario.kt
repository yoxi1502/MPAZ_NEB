package com.example.mpaz_neb.model

/** Perfiles con cuenta protegida en ms-usuarios (el estudiante no tiene cuenta: usa un código). */
enum class PerfilUsuario(val etiqueta: String) {
    ADMINISTRADOR("Administrador"),
    DOCENTE_UTP("Docente / UTP"),
    ASISTENTE("Asistente de aula")
}

/**
 * Usuario con sesión iniciada en el dispositivo.
 * Lo entrega ms-usuarios al hacer login (sin la contraseña) y se recuerda en DataStore.
 */
data class UsuarioSesion(
    val id: Long,
    val alias: String,
    val perfil: PerfilUsuario,
    val ultimoAcceso: Long,
    val correo: String = ""
) {
    /** El rol (clase con herencia) define qué puede hacer este usuario en la app. */
    val rol: Rol get() = Rol.de(perfil)
}

data class UsuarioSesionUiState(
    val cargando: Boolean = true,
    val usuario: UsuarioSesion? = null
)

/** Cuenta tal como la ve el administrador en "Gestión de cuentas". */
data class CuentaUsuario(
    val id: Long,
    val alias: String,
    val correo: String,
    val perfil: PerfilUsuario,
    val activa: Boolean
)
