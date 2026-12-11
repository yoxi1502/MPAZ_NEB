package com.example.mpaz_neb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel as obtenerViewModel
import androidx.navigation.NavController
import com.example.mpaz_neb.model.Rol
import com.example.mpaz_neb.ui.components.AvisoError
import com.example.mpaz_neb.ui.components.AvisoExito
import com.example.mpaz_neb.ui.components.CampoClave
import com.example.mpaz_neb.ui.components.CampoTexto
import com.example.mpaz_neb.ui.components.PantallaFormulario
import com.example.mpaz_neb.viewmodel.PerfilViewModel

/** "Mi perfil": cambiar el nombre visible y, opcionalmente, la contraseña. */
@Composable
fun PerfilScreen(
    navController: NavController,
    perfilViewModel: PerfilViewModel = obtenerViewModel(factory = PerfilViewModel.Factory)
) {
    val estado by perfilViewModel.uiState.collectAsState()

    PantallaFormulario(
        titulo = "Mi perfil",
        subtitulo = "Actualiza tu nombre visible o cambia tu contraseña.",
        onVolver = { navController.popBackStack() },
        volverHabilitado = !estado.guardando
    ) {
        Card(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.AccountCircle, contentDescription = null)
                Column {
                    Text(estado.correo, fontWeight = FontWeight.Bold)
                    // Polimorfismo: cada rol entrega su propia descripción
                    estado.perfil?.let { perfil ->
                        val rol = Rol.de(perfil)
                        Text(rol.nombre, style = MaterialTheme.typography.labelLarge)
                        Text(rol.descripcion(), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        CampoTexto(
            valor = estado.alias,
            onCambio = perfilViewModel::actualizarAlias,
            etiqueta = "Nombre visible",
            icono = Icons.Default.Badge,
            error = estado.errorAlias,
            habilitado = !estado.guardando
        )

        HorizontalDivider()
        Text("Cambiar contraseña (opcional)", style = MaterialTheme.typography.titleMedium)

        CampoClave(
            valor = estado.claveActual,
            onCambio = perfilViewModel::actualizarClaveActual,
            etiqueta = "Contraseña actual",
            error = estado.errorClaveActual,
            habilitado = !estado.guardando
        )
        CampoClave(
            valor = estado.claveNueva,
            onCambio = perfilViewModel::actualizarClaveNueva,
            etiqueta = "Contraseña nueva",
            error = estado.errorClaveNueva,
            habilitado = !estado.guardando,
            ayuda = "Déjala vacía si no quieres cambiarla."
        )
        CampoClave(
            valor = estado.confirmacion,
            onCambio = perfilViewModel::actualizarConfirmacion,
            etiqueta = "Repetir contraseña nueva",
            error = estado.errorConfirmacion,
            habilitado = !estado.guardando
        )

        AvisoError(estado.errorGeneral)
        AvisoExito(estado.mensaje)

        Button(
            onClick = perfilViewModel::guardar,
            enabled = !estado.guardando,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) { Text(if (estado.guardando) "Guardando…" else "Guardar cambios") }
    }
}
