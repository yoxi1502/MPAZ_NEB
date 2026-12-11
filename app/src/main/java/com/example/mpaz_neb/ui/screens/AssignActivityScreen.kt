package com.example.mpaz_neb.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel as obtenerViewModel
import androidx.navigation.NavHostController
import com.example.mpaz_neb.model.EstadoSesion
import com.example.mpaz_neb.model.ModuloActividad
import com.example.mpaz_neb.model.UsuarioSesion
import com.example.mpaz_neb.model.Permiso
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Campaign
import java.text.DateFormat
import java.util.Date
import com.example.mpaz_neb.navigation.Screen
import com.example.mpaz_neb.repository.SesionAulaRepository
import com.example.mpaz_neb.viewmodel.SesionAulaViewModel
import com.example.mpaz_neb.viewmodel.PreferenciasViewModel
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun AssignActivityScreen(
    navController: NavHostController,
    usuario: UsuarioSesion,
    onCerrarSesion: () -> Unit,
    sesionViewModel: SesionAulaViewModel = obtenerViewModel(factory = SesionAulaViewModel.Factory),
    preferenciasViewModel: PreferenciasViewModel = obtenerViewModel()
) {
    val estado by sesionViewModel.uiState.collectAsState()
    val preferencias by preferenciasViewModel.uiState.collectAsState()
    val sesionAbierta = estado.sesion?.estado?.let { it != EstadoSesion.FINALIZADA } == true

    BackHandler(enabled = estado.guardando) { }

    // GET a ms-sesiones: muestra si hay una sesión abierta en este dispositivo
    LaunchedEffect(Unit) { sesionViewModel.cargarSesion() }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    enabled = !estado.guardando,
                    onClick = onCerrarSesion
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión")
                }

                Row {
                    TextButton(
                        enabled = !estado.guardando,
                        onClick = {
                            navController.navigate(Screen.Perfil.route) { launchSingleTop = true }
                        }
                    ) { Text("Mi perfil") }
                    TextButton(
                        enabled = !estado.guardando,
                        onClick = {
                            navController.navigate(Screen.Progreso.route) { launchSingleTop = true }
                        }
                    ) { Text("Resultados") }
                }
            }

            EncabezadoUsuario(usuario)

            OutlinedButton(
                onClick = {
                    navController.navigate(Screen.Comunicados.route) { launchSingleTop = true }
                },
                enabled = !estado.guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Comunicados del equipo (API REST)")
            }

            // El botón aparece según el permiso del rol, no según un perfil fijo
            if (usuario.rol.puede(Permiso.GESTIONAR_CATALOGO)) {
                FilledTonalButton(
                    onClick = {
                        navController.navigate(Screen.Catalogo.route) { launchSingleTop = true }
                    },
                    enabled = !estado.guardando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Catálogo de actividades")
                }
            }

            Text(
                text = "Asignar actividad",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Elige la práctica y el estudiante que la realizará en este dispositivo.")

            if (estado.cargando) {
                CircularProgressIndicator()
            }

            estado.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(
                    onClick = sesionViewModel::cargarSesion,
                    enabled = !estado.guardando
                ) { Text("Reintentar lectura") }
            }

            if (sesionAbierta) {
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Ya hay una sesión abierta", fontWeight = FontWeight.Bold)
                        Text("${estado.sesion?.estudiante} · ${estado.sesion?.modulo?.etiqueta}")
                        Text("Abre la sesión para continuar o finalizarla antes de crear otra.")
                        Button(
                            onClick = {
                                navController.navigate(Screen.SesionEnCurso.route) { launchSingleTop = true }
                            },
                            enabled = !estado.guardando
                        ) { Text("Abrir sesión actual") }
                    }
                }
            }

            val habilitado = !estado.cargando && !estado.guardando && !sesionAbierta

            Text("Módulo", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModuloActividad.entries.forEach { modulo ->
                    FilterChip(
                        selected = estado.modulo == modulo,
                        onClick = { sesionViewModel.seleccionarModulo(modulo) },
                        label = { Text(modulo.etiqueta) },
                        enabled = habilitado,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SelectorAsignacion(
                titulo = "Nivel / Curso",
                valor = estado.curso,
                opciones = SesionAulaRepository.CURSOS,
                habilitado = habilitado,
                error = estado.errorCurso,
                onSeleccion = sesionViewModel::seleccionarCurso
            )

            val opciones = estado.opcionesActividad
            val seleccionada = estado.actividadSeleccionada
            if (seleccionada != null) {
                SelectorAsignacion(
                    titulo = "Actividad del catálogo",
                    valor = seleccionada.descripcionCorta,
                    opciones = opciones.map { it.descripcionCorta },
                    habilitado = habilitado,
                    onSeleccion = { texto ->
                        opciones.firstOrNull { it.descripcionCorta == texto }
                            ?.let(sesionViewModel::seleccionarActividad)
                    }
                )
                Text(
                    text = "Objetivo: ${seleccionada.objetivo}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (estado.errorActividades != null) {
                // ms-actividades no respondió: se ofrece volver a intentarlo
                Text(
                    text = estado.errorActividades.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = sesionViewModel::cargarActividades) {
                    Text("Reintentar")
                }
            } else if (estado.curso.isBlank()) {
                Text(
                    text = "Elige un curso para ver las actividades disponibles.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "No hay actividades disponibles para ${estado.modulo.etiqueta} " +
                            "en ${estado.curso}. Elige otro curso o pide a UTP que publique una.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SelectorAsignacion(
                titulo = "Estudiante asignado",
                valor = estado.estudiante,
                opciones = SesionAulaRepository.ESTUDIANTES,
                habilitado = habilitado,
                error = estado.errorEstudiante,
                onSeleccion = sesionViewModel::seleccionarEstudiante
            )

            Button(
                enabled = habilitado,
                onClick = {
                    sesionViewModel.generarCodigo(asistente = usuario.alias) {
                        navController.navigate(Screen.SesionEnCurso.route) { launchSingleTop = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text(if (estado.guardando) "Guardando sesión…" else "Generar código de sesión")
            }

            ApoyosDelDispositivo(
                lecturaEnVoz = preferencias.lecturaEnVoz,
                onLecturaEnVoz = preferenciasViewModel::cambiarLecturaEnVoz
            )

            Text(
                "Los estudiantes de la lista son alias de demostración.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Interruptor para activar o desactivar la lectura en voz alta en este dispositivo. */
@Composable
private fun ApoyosDelDispositivo(
    lecturaEnVoz: Boolean,
    onLecturaEnVoz: (Boolean) -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Apoyos para el estudiante", fontWeight = FontWeight.Bold)
            FilaInterruptor(
                icono = Icons.AutoMirrored.Filled.VolumeUp,
                titulo = "Lectura en voz alta",
                descripcion = "Botón para escuchar textos y preguntas.",
                activo = lecturaEnVoz,
                onCambio = onLecturaEnVoz
            )
        }
    }
}

@Composable
private fun FilaInterruptor(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    activo: Boolean,
    onCambio: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icono, contentDescription = null)
        Column(Modifier.weight(1f)) {
            Text(titulo)
            Text(descripcion, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = activo, onCheckedChange = onCambio)
    }
}

@Composable
private fun EncabezadoUsuario(usuario: UsuarioSesion) {
    val ultimoAcceso = remember(usuario.ultimoAcceso) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(usuario.ultimoAcceso))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Column {
                Text("Hola, ${usuario.alias}", fontWeight = FontWeight.Bold)
                Text(
                    "${usuario.perfil.etiqueta} · Último acceso: $ultimoAcceso",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorAsignacion(
    titulo: String,
    valor: String,
    opciones: List<String>,
    habilitado: Boolean,
    error: String? = null,
    onSeleccion: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido && habilitado,
        onExpandedChange = { if (habilitado) expandido = !expandido }
    ) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(titulo) },
            placeholder = { Text("Selecciona una opción") },
            isError = error != null,
            leadingIcon = if (error != null) {
                {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else null,
            supportingText = if (error != null) {
                { Text(error) }
            } else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expandido && habilitado,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
