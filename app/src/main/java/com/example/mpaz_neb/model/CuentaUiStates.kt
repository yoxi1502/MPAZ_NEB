package com.example.mpaz_neb.model

/** Formulario "Crear cuenta". */
data class RegistroUiState(
    val alias: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val errorAlias: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val enviando: Boolean = false,
    val registrada: Boolean = false
)

/** Recuperación de contraseña en dos pasos: pedir el código y restablecer. */
data class RecuperarClaveUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.PEDIR_CODIGO,
    val correo: String = "",
    val codigo: String = "",
    val claveNueva: String = "",
    val confirmacion: String = "",
    val codigoDemo: String? = null,
    val errorCorreo: String? = null,
    val errorCodigo: String? = null,
    val errorClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val mensaje: String? = null,
    val enviando: Boolean = false,
    val terminado: Boolean = false
)

enum class PasoRecuperacion { PEDIR_CODIGO, RESTABLECER }

/** Pantalla "Mi perfil". */
data class PerfilUiState(
    val correo: String = "",
    val perfil: PerfilUsuario? = null,
    val alias: String = "",
    val claveActual: String = "",
    val claveNueva: String = "",
    val confirmacion: String = "",
    val errorAlias: String? = null,
    val errorClaveActual: String? = null,
    val errorClaveNueva: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val mensaje: String? = null,
    val guardando: Boolean = false
)

/** Pantalla "Gestión de cuentas" (Administrador). */
data class GestionCuentasUiState(
    val cuentas: List<CuentaUsuario> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val procesandoId: Long? = null,
    val cuentaAEliminar: CuentaUsuario? = null,
    // Formulario de cuenta nueva
    val formularioAbierto: Boolean = false,
    val alias: String = "",
    val correo: String = "",
    val clave: String = "",
    val perfil: PerfilUsuario = PerfilUsuario.ASISTENTE,
    val errorAlias: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val guardando: Boolean = false
) {
    /** Primero las cuentas pendientes de activación, luego por nombre. */
    val cuentasOrdenadas: List<CuentaUsuario>
        get() = cuentas.sortedWith(compareBy<CuentaUsuario> { it.activa }.thenBy { it.alias.lowercase() })

    val pendientes: Int get() = cuentas.count { !it.activa }
}
