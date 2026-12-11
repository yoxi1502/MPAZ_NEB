package com.example.mpaz_neb.model

/** Acciones de la app que se habilitan según el rol. */
enum class Permiso {
    GESTIONAR_CUENTAS,
    GESTIONAR_CATALOGO,
    ASIGNAR_ACTIVIDADES,
    USAR_CAMARA,
    VER_RESULTADOS,
    VER_COMUNICADOS,
    EDITAR_PERFIL,
    RESPONDER_ACTIVIDADES
}

/**
 * Roles de MPAZ NEB modelados con programación orientada a objetos.
 *
 * - Herencia: cada rol es una subclase de [Rol] y hereda su comportamiento común
 *   ([puede], [esPersonal]).
 * - Polimorfismo: cada subclase sobrescribe [permisos], [rutaInicio] y [descripcion];
 *   la navegación y las pantallas trabajan con el tipo [Rol] sin saber cuál es,
 *   y cada objeto responde según su clase.
 * - Encapsulamiento: los permisos solo se consultan con [puede].
 *
 * Son 4 roles con privilegios distintos: Administrador, Docente/UTP y Asistente
 * inician sesión con cuenta; el Estudiante entra con el código de sesión.
 */
sealed class Rol(val nombre: String) {

    /** Permisos propios de cada rol (cada subclase define los suyos). */
    protected abstract val permisos: Set<Permiso>

    /** Ruta de la pantalla principal del rol después de ingresar. */
    abstract val rutaInicio: String

    /** Texto que explica en la app qué hace cada rol. */
    abstract fun descripcion(): String

    /** Comportamiento común heredado por todos los roles. */
    fun puede(permiso: Permiso): Boolean = permiso in permisos

    /** El personal del colegio inicia sesión con cuenta; el estudiante no. */
    open val esPersonal: Boolean = true

    object Administrador : Rol("Administrador") {
        override val permisos = setOf(
            Permiso.GESTIONAR_CUENTAS,
            Permiso.VER_RESULTADOS,
            Permiso.VER_COMUNICADOS,
            Permiso.EDITAR_PERFIL
        )
        override val rutaInicio = Rol.RUTA_GESTION_CUENTAS
        override fun descripcion() =
            "Crea, activa, desactiva y elimina las cuentas del equipo. Revisa los resultados."
    }

    object DocenteUtp : Rol("Docente / UTP") {
        override val permisos = setOf(
            Permiso.GESTIONAR_CATALOGO,
            Permiso.ASIGNAR_ACTIVIDADES,
            Permiso.USAR_CAMARA,
            Permiso.VER_RESULTADOS,
            Permiso.VER_COMUNICADOS,
            Permiso.EDITAR_PERFIL
        )
        override val rutaInicio = Rol.RUTA_ASIGNAR
        override fun descripcion() =
            "Administra el catálogo de actividades y también puede asignarlas."
    }

    object Asistente : Rol("Asistente de aula") {
        override val permisos = setOf(
            Permiso.ASIGNAR_ACTIVIDADES,
            Permiso.USAR_CAMARA,
            Permiso.VER_RESULTADOS,
            Permiso.VER_COMUNICADOS,
            Permiso.EDITAR_PERFIL
        )
        override val rutaInicio = Rol.RUTA_ASIGNAR
        override fun descripcion() =
            "Asigna actividades, acompaña al estudiante y registra observaciones."
    }

    object Estudiante : Rol("Estudiante") {
        override val permisos = setOf(Permiso.RESPONDER_ACTIVIDADES)
        override val rutaInicio = Rol.RUTA_CODIGO_ESTUDIANTE
        override val esPersonal = false
        override fun descripcion() =
            "Ingresa con el código de su asistente y responde Lectura o Matemática."
    }

    companion object {
        // Mismas rutas que navigation/Screen (el modelo no depende de la capa de navegación)
        const val RUTA_GESTION_CUENTAS = "gestion_cuentas"
        const val RUTA_ASIGNAR = "assign_activity"
        const val RUTA_CODIGO_ESTUDIANTE = "student_code"

        /** Todos los roles de la app, en orden de privilegios. */
        val todos: List<Rol> get() = listOf(Administrador, DocenteUtp, Asistente, Estudiante)

        /** Convierte el perfil que envía ms-usuarios en su objeto de rol. */
        fun de(perfil: PerfilUsuario): Rol = when (perfil) {
            PerfilUsuario.ADMINISTRADOR -> Administrador
            PerfilUsuario.DOCENTE_UTP -> DocenteUtp
            PerfilUsuario.ASISTENTE -> Asistente
        }
    }
}
