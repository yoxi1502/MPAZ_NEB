package com.example.mpaz_neb.navigation

import com.example.mpaz_neb.model.Rol

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object TeacherLogin : Screen("teacher_login")
    object StudentCode : Screen(Rol.RUTA_CODIGO_ESTUDIANTE)
    object AssignActivity : Screen(Rol.RUTA_ASIGNAR)
    object SesionEnCurso : Screen("sesion_en_curso")
    object Lectura : Screen("lectura")
    object Matematica : Screen("matematica")
    object Progreso : Screen("progreso")
    object Camara : Screen("camara")
    object Catalogo : Screen("catalogo")
    object Comunicados : Screen("comunicados")

    // Cuentas: acceso público (registro y recuperación) y pantallas por rol
    object Registro : Screen("registro")
    object RecuperarClave : Screen("recuperar_clave")
    object Perfil : Screen("perfil")
    object GestionCuentas : Screen(Rol.RUTA_GESTION_CUENTAS)

    /** Formulario de actividad: sin id crea una nueva, con id la edita. */
    object ActividadForm : Screen("actividad_form?id={id}") {
        fun crear(id: Long?): String =
            if (id == null) "actividad_form" else "actividad_form?id=$id"
    }
}
