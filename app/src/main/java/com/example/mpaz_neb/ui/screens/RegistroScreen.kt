package com.example.mpaz_neb.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel as obtenerViewModel
import androidx.navigation.NavController
import com.example.mpaz_neb.ui.components.AvisoError
import com.example.mpaz_neb.ui.components.AvisoExito
import com.example.mpaz_neb.ui.components.CampoClave
import com.example.mpaz_neb.ui.components.CampoTexto
import com.example.mpaz_neb.ui.components.PantallaFormulario
import com.example.mpaz_neb.viewmodel.RegistroViewModel

/** Formulario "Crear cuenta": la cuenta queda pendiente hasta que el administrador la active. */
@Composable
fun RegistroScreen(
    navController: NavController,
    registroViewModel: RegistroViewModel = obtenerViewModel(factory = RegistroViewModel.Factory)
) {
    val estado by registroViewModel.uiState.collectAsState()
    val bloqueado = estado.enviando || estado.registrada

    PantallaFormulario(
        titulo = "Crear cuenta",
        subtitulo = "Cuenta para asistentes de aula. El administrador la activará antes del primer ingreso.",
        onVolver = { navController.popBackStack() },
        volverHabilitado = !estado.enviando
    ) {
        CampoTexto(
            valor = estado.alias,
            onCambio = registroViewModel::actualizarAlias,
            etiqueta = "Nombre visible",
            icono = Icons.Default.Badge,
            error = estado.errorAlias,
            habilitado = !bloqueado,
            ayuda = "Ej: Asistente Aula B (sin RUT ni datos reales)."
        )
        CampoTexto(
            valor = estado.correo,
            onCambio = registroViewModel::actualizarCorreo,
            etiqueta = "Correo electrónico",
            icono = Icons.Default.Email,
            error = estado.errorCorreo,
            habilitado = !bloqueado,
            tipoTeclado = KeyboardType.Email
        )
        CampoClave(
            valor = estado.clave,
            onCambio = registroViewModel::actualizarClave,
            etiqueta = "Contraseña",
            error = estado.errorClave,
            habilitado = !bloqueado,
            ayuda = "Mínimo 6 caracteres, con letras y números."
        )
        CampoClave(
            valor = estado.confirmacion,
            onCambio = registroViewModel::actualizarConfirmacion,
            etiqueta = "Repetir contraseña",
            error = estado.errorConfirmacion,
            habilitado = !bloqueado
        )

        AvisoError(estado.errorGeneral)
        AvisoExito(
            if (estado.registrada) "Cuenta creada. Queda pendiente hasta que el administrador la active." else null
        )

        if (estado.registrada) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Volver al inicio de sesión") }
        } else {
            Button(
                onClick = registroViewModel::registrar,
                enabled = !estado.enviando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) {
                if (estado.enviando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Creando cuenta…")
                } else {
                    Text("Crear cuenta")
                }
            }
        }
    }
}
