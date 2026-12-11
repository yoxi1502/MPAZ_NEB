package com.example.mpaz_neb.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel as obtenerViewModel
import androidx.navigation.NavHostController
import com.example.mpaz_neb.model.CuentaUsuario
import com.example.mpaz_neb.model.GestionCuentasUiState
import com.example.mpaz_neb.model.PerfilUsuario
import com.example.mpaz_neb.model.Rol
import com.example.mpaz_neb.model.UsuarioSesion
import com.example.mpaz_neb.navigation.Screen
import com.example.mpaz_neb.ui.components.CampoClave
import com.example.mpaz_neb.ui.components.CampoTexto
import com.example.mpaz_neb.viewmodel.GestionCuentasViewModel

/** Pantalla principal del Administrador: CRUD de las cuentas del equipo contra ms-usuarios. */
@Composable
fun GestionCuentasScreen(
    navController: NavHostController,
    usuario: UsuarioSesion,
    onCerrarSesion: () -> Unit,
    cuentasViewModel: GestionCuentasViewModel = obtenerViewModel(factory = GestionCuentasViewModel.Factory)
) {
    val estado by cuentasViewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            cuentasViewModel.limpiarMensaje()
        }
    }

    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = onCerrarSesion) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Cerrar sesión")
                            }
                            Row {
                                TextButton(onClick = { navController.navigate(Screen.Perfil.route) }) { Text("Mi perfil") }
                                TextButton(onClick = { navController.navigate(Screen.Progreso.route) }) { Text("Resultados") }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(36.dp))
                            Column {
                                Text("Hola, ${usuario.alias}", fontWeight = FontWeight.Bold)
                                Text(usuario.rol.descripcion(), style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        OutlinedButton(
                            onClick = { navController.navigate(Screen.Comunicados.route) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Comunicados del equipo (API REST)")
                        }

                        Text("Gestión de cuentas", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (estado.pendientes > 0) "${estado.pendientes} cuenta(s) esperan activación."
                            else "Activa, desactiva o elimina las cuentas del equipo pedagógico."
                        )

                        Button(
                            onClick = cuentasViewModel::abrirFormulario,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Nueva cuenta")
                        }

                        if (estado.cargando) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                        estado.error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = cuentasViewModel::cargar) { Text("Reintentar") }
                        }
                    }
                }

                items(estado.cuentasOrdenadas, key = { it.id }) { cuenta ->
                    TarjetaCuenta(
                        cuenta = cuenta,
                        esUsuarioActual = cuenta.id == usuario.id,
                        procesando = estado.procesandoId == cuenta.id,
                        onCambiarEstado = { activa -> cuentasViewModel.cambiarEstado(cuenta, activa) },
                        onEliminar = { cuentasViewModel.pedirEliminar(cuenta) },
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().animateItem()
                    )
                }
            }

            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
        }
    }

    estado.cuentaAEliminar?.let { cuenta ->
        AlertDialog(
            onDismissRequest = cuentasViewModel::cancelarEliminar,
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("¿Eliminar la cuenta?") },
            text = { Text("Se eliminará la cuenta de ${cuenta.alias} (${cuenta.correo}). Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = cuentasViewModel::confirmarEliminar) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = cuentasViewModel::cancelarEliminar) { Text("Cancelar") } }
        )
    }

    if (estado.formularioAbierto) {
        FormularioNuevaCuenta(estado, cuentasViewModel)
    }
}

/** Tarjeta de una cuenta: perfil (rol), estado con interruptor y botón eliminar. */
@Composable
private fun TarjetaCuenta(
    cuenta: CuentaUsuario,
    esUsuarioActual: Boolean,
    procesando: Boolean,
    onCambiarEstado: (Boolean) -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = if (cuenta.activa) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.ManageAccounts, contentDescription = null)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(cuenta.alias + if (esUsuarioActual) " (tú)" else "", fontWeight = FontWeight.Bold)
                Text(cuenta.correo, style = MaterialTheme.typography.bodySmall)
                AssistChip(onClick = {}, label = { Text(Rol.de(cuenta.perfil).nombre) })
                Text(
                    if (cuenta.activa) "Activa" else "Pendiente / desactivada",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (cuenta.activa) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            if (procesando) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Switch(
                    checked = cuenta.activa,
                    onCheckedChange = onCambiarEstado,
                    enabled = !esUsuarioActual
                )
                IconButton(onClick = onEliminar, enabled = !esUsuarioActual) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar cuenta de ${cuenta.alias}")
                }
            }
        }
    }
}

/** Diálogo con el formulario de cuenta nueva (validado en el ViewModel). */
@Composable
private fun FormularioNuevaCuenta(estado: GestionCuentasUiState, viewModel: GestionCuentasViewModel) {
    AlertDialog(
        onDismissRequest = { if (!estado.guardando) viewModel.cerrarFormulario() },
        title = { Text("Nueva cuenta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    valor = estado.alias,
                    onCambio = viewModel::actualizarAlias,
                    etiqueta = "Nombre visible",
                    icono = Icons.Default.Badge,
                    error = estado.errorAlias,
                    habilitado = !estado.guardando
                )
                CampoTexto(
                    valor = estado.correo,
                    onCambio = viewModel::actualizarCorreo,
                    etiqueta = "Correo",
                    icono = Icons.Default.Email,
                    error = estado.errorCorreo,
                    habilitado = !estado.guardando,
                    tipoTeclado = KeyboardType.Email
                )
                CampoClave(
                    valor = estado.clave,
                    onCambio = viewModel::actualizarClave,
                    etiqueta = "Contraseña inicial",
                    error = estado.errorClave,
                    habilitado = !estado.guardando
                )
                Text("Perfil", style = MaterialTheme.typography.labelLarge)
                Column {
                    PerfilUsuario.entries.forEach { perfil ->
                        FilterChip(
                            selected = estado.perfil == perfil,
                            onClick = { viewModel.actualizarPerfil(perfil) },
                            label = { Text(Rol.de(perfil).nombre) },
                            enabled = !estado.guardando
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::crearCuenta, enabled = !estado.guardando) {
                Text(if (estado.guardando) "Creando…" else "Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = viewModel::cerrarFormulario, enabled = !estado.guardando) { Text("Cancelar") }
        }
    )
}
