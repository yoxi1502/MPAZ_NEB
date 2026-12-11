package com.example.mpaz_neb.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel as obtenerViewModel
import androidx.navigation.NavController
import com.example.mpaz_neb.model.PasoRecuperacion
import com.example.mpaz_neb.ui.components.AvisoError
import com.example.mpaz_neb.ui.components.AvisoExito
import com.example.mpaz_neb.ui.components.CampoClave
import com.example.mpaz_neb.ui.components.CampoTexto
import com.example.mpaz_neb.ui.components.PantallaFormulario
import com.example.mpaz_neb.viewmodel.RecuperarClaveViewModel

/** Recuperar contraseña: 1) pedir el código con el correo, 2) cambiar la contraseña con el código. */
@Composable
fun RecuperarClaveScreen(
    navController: NavController,
    recuperarViewModel: RecuperarClaveViewModel = obtenerViewModel(factory = RecuperarClaveViewModel.Factory)
) {
    val estado by recuperarViewModel.uiState.collectAsState()

    PantallaFormulario(
        titulo = "Recuperar contraseña",
        subtitulo = "Te enviaremos un código de 6 dígitos que vence en 15 minutos.",
        onVolver = { navController.popBackStack() },
        volverHabilitado = !estado.enviando
    ) {
        // Transición animada entre el paso 1 y el paso 2
        AnimatedContent(targetState = estado.paso, label = "pasoRecuperacion") { paso ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (paso) {
                    PasoRecuperacion.PEDIR_CODIGO -> {
                        CampoTexto(
                            valor = estado.correo,
                            onCambio = recuperarViewModel::actualizarCorreo,
                            etiqueta = "Correo de tu cuenta",
                            icono = Icons.Default.Email,
                            error = estado.errorCorreo,
                            habilitado = !estado.enviando,
                            tipoTeclado = KeyboardType.Email
                        )
                        Button(
                            onClick = recuperarViewModel::solicitarCodigo,
                            enabled = !estado.enviando,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        ) { Text(if (estado.enviando) "Enviando…" else "Enviar código") }
                    }

                    PasoRecuperacion.RESTABLECER -> {
                        estado.codigoDemo?.let { CodigoSimulado(estado.correo, it) }
                        CampoTexto(
                            valor = estado.codigo,
                            onCambio = recuperarViewModel::actualizarCodigo,
                            etiqueta = "Código de 6 dígitos",
                            icono = Icons.Default.Pin,
                            error = estado.errorCodigo,
                            habilitado = !estado.enviando && !estado.terminado,
                            tipoTeclado = KeyboardType.Number
                        )
                        CampoClave(
                            valor = estado.claveNueva,
                            onCambio = recuperarViewModel::actualizarClaveNueva,
                            etiqueta = "Contraseña nueva",
                            error = estado.errorClave,
                            habilitado = !estado.enviando && !estado.terminado,
                            ayuda = "Mínimo 6 caracteres, con letras y números."
                        )
                        CampoClave(
                            valor = estado.confirmacion,
                            onCambio = recuperarViewModel::actualizarConfirmacion,
                            etiqueta = "Repetir contraseña nueva",
                            error = estado.errorConfirmacion,
                            habilitado = !estado.enviando && !estado.terminado
                        )
                        if (estado.terminado) {
                            OutlinedButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text("Ir a iniciar sesión") }
                        } else {
                            Button(
                                onClick = recuperarViewModel::restablecer,
                                enabled = !estado.enviando,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            ) { Text(if (estado.enviando) "Guardando…" else "Cambiar contraseña") }
                            TextButton(onClick = recuperarViewModel::volverAPedirCodigo, enabled = !estado.enviando) {
                                Text("Pedir otro código")
                            }
                        }
                    }
                }
            }
        }

        AvisoError(estado.errorGeneral)
        AvisoExito(estado.mensaje.takeIf { estado.terminado })
    }
}

/**
 * En un sistema real el código llegaría por correo. Esta demostración no tiene
 * servidor de correo, así que la app muestra el código que respondió ms-usuarios.
 */
@Composable
private fun CodigoSimulado(correo: String, codigo: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.MarkEmailRead, contentDescription = null)
            Column {
                Text("Correo simulado para $correo", style = MaterialTheme.typography.labelLarge)
                Text("Tu código es $codigo", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
