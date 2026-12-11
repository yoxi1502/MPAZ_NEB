package com.example.mpaz_neb.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.mpaz_neb.ui.screens.ActividadFormScreen
import com.example.mpaz_neb.ui.screens.CatalogoScreen
import com.example.mpaz_neb.ui.screens.PostScreen
import com.example.mpaz_neb.viewmodel.ActividadFormViewModel
import com.example.mpaz_neb.model.Permiso
import com.example.mpaz_neb.model.UsuarioSesion
import com.example.mpaz_neb.model.UsuarioSesionUiState
import com.example.mpaz_neb.ui.screens.AssignActivityScreen
import com.example.mpaz_neb.ui.screens.CamaraScreen
import com.example.mpaz_neb.ui.screens.GestionCuentasScreen
import com.example.mpaz_neb.ui.screens.PerfilScreen
import com.example.mpaz_neb.ui.screens.RecuperarClaveScreen
import com.example.mpaz_neb.ui.screens.RegistroScreen
import com.example.mpaz_neb.ui.screens.HomeScreen
import com.example.mpaz_neb.ui.screens.LecturaScreen
import com.example.mpaz_neb.ui.screens.MatematicaScreen
import com.example.mpaz_neb.ui.screens.ProgresoScreen
import com.example.mpaz_neb.ui.screens.SesionEnCursoScreen
import com.example.mpaz_neb.ui.screens.StudentCodeScreen
import com.example.mpaz_neb.ui.screens.TeacherLoginScreen
import com.example.mpaz_neb.viewmodel.SesionUsuarioViewModel

private const val DURACION_TRANSICION = 320

@Composable
fun AppNavigation(
    navController: NavHostController,
    sesionUsuarioViewModel: SesionUsuarioViewModel
) {
    val sesionUsuario by sesionUsuarioViewModel.uiState.collectAsState()

    val cerrarSesion: () -> Unit = {
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Home.route) { inclusive = true }
            launchSingleTop = true
        }
        sesionUsuarioViewModel.cerrarSesion()
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        // Transiciones animadas entre pantallas
        enterTransition = {
            fadeIn(tween(DURACION_TRANSICION)) +
                    slideInHorizontally(tween(DURACION_TRANSICION)) { ancho -> ancho / 5 }
        },
        exitTransition = {
            fadeOut(tween(DURACION_TRANSICION / 2))
        },
        popEnterTransition = {
            fadeIn(tween(DURACION_TRANSICION))
        },
        popExitTransition = {
            fadeOut(tween(DURACION_TRANSICION / 2)) +
                    slideOutHorizontally(tween(DURACION_TRANSICION)) { ancho -> ancho / 5 }
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.TeacherLogin.route) {
            TeacherLoginScreen(navController = navController)
        }

        composable(Screen.StudentCode.route) {
            StudentCodeScreen(navController = navController)
        }

        composable(Screen.Registro.route) {
            RegistroScreen(navController = navController)
        }

        composable(Screen.RecuperarClave.route) {
            RecuperarClaveScreen(navController = navController)
        }

        // ---- Rutas protegidas: cada una exige un permiso del rol (clase Rol) ----

        composable(Screen.GestionCuentas.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.GESTIONAR_CUENTAS) { usuario ->
                GestionCuentasScreen(
                    navController = navController,
                    usuario = usuario,
                    onCerrarSesion = cerrarSesion
                )
            }
        }

        composable(Screen.Perfil.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.EDITAR_PERFIL) {
                PerfilScreen(navController = navController)
            }
        }

        composable(Screen.AssignActivity.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.ASIGNAR_ACTIVIDADES) { usuario ->
                AssignActivityScreen(
                    navController = navController,
                    usuario = usuario,
                    onCerrarSesion = cerrarSesion
                )
            }
        }

        composable(Screen.SesionEnCurso.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.ASIGNAR_ACTIVIDADES) {
                SesionEnCursoScreen(navController = navController)
            }
        }

        composable(Screen.Progreso.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.VER_RESULTADOS) {
                ProgresoScreen(navController = navController)
            }
        }

        // Recurso de la asistente: foto del trabajo como evidencia de la práctica
        composable(Screen.Camara.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.USAR_CAMARA) {
                CamaraScreen(navController = navController)
            }
        }

        // Comunicados del equipo desde la API REST (todo el personal)
        composable(Screen.Comunicados.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.VER_COMUNICADOS) {
                PostScreen(navController = navController)
            }
        }

        // ---- Solo el rol Docente / UTP gestiona el catálogo ----

        composable(Screen.Catalogo.route) {
            RutaProtegida(sesionUsuario, navController, Permiso.GESTIONAR_CATALOGO) {
                CatalogoScreen(navController = navController)
            }
        }

        composable(
            route = Screen.ActividadForm.route,
            arguments = listOf(
                navArgument(ActividadFormViewModel.ARG_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            RutaProtegida(sesionUsuario, navController, Permiso.GESTIONAR_CATALOGO) {
                ActividadFormScreen(navController = navController)
            }
        }

        // ---- Actividades del estudiante ----

        composable(Screen.Lectura.route) {
            LecturaScreen(navController = navController)
        }

        composable(Screen.Matematica.route) {
            MatematicaScreen(
                navController = navController,
                onNavigate = { evento ->
                    when (evento) {
                        is NavigationEvent.NavigateTo -> {
                            navController.navigate(evento.route.route) {
                                launchSingleTop = evento.singleTop
                                evento.popupToRoute?.let { destino ->
                                    popUpTo(destino.route) {
                                        inclusive = evento.inclusive
                                    }
                                }
                            }
                        }

                        NavigationEvent.PopBackStack -> navController.popBackStack()
                        NavigationEvent.NavigateUp -> navController.navigateUp()
                    }
                }
            )
        }
    }
}

/**
 * Muestra el contenido solo si hay una sesión iniciada y su rol tiene el [permiso].
 * - Sin sesión: redirige al login.
 * - Con sesión pero sin permiso: redirige a la pantalla de inicio de su rol.
 * La decisión la toma el objeto Rol (polimorfismo): la navegación no pregunta qué perfil es.
 * Mientras la pantalla sale tras cerrar sesión, se mantiene el último usuario.
 */
@Composable
private fun RutaProtegida(
    estado: UsuarioSesionUiState,
    navController: NavHostController,
    permiso: Permiso,
    contenido: @Composable (UsuarioSesion) -> Unit
) {
    val ultimoUsuario = remember { mutableStateOf<UsuarioSesion?>(null) }
    SideEffect {
        if (estado.usuario != null) ultimoUsuario.value = estado.usuario
    }
    val usuario = estado.usuario ?: ultimoUsuario.value

    when {
        estado.cargando -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        usuario == null -> {
            LaunchedEffect(Unit) {
                navController.navigate(Screen.TeacherLogin.route) {
                    popUpTo(Screen.Home.route)
                    launchSingleTop = true
                }
            }
        }

        !usuario.rol.puede(permiso) -> {
            LaunchedEffect(Unit) {
                navController.navigate(usuario.rol.rutaInicio) {
                    popUpTo(Screen.Home.route)
                    launchSingleTop = true
                }
            }
        }

        else -> contenido(usuario)
    }
}
