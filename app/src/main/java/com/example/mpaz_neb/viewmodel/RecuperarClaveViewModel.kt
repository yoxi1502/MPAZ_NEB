package com.example.mpaz_neb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mpaz_neb.data.local.UsuarioSesionStore
import com.example.mpaz_neb.model.PasoRecuperacion
import com.example.mpaz_neb.model.RecuperarClaveUiState
import com.example.mpaz_neb.repository.UsuarioRepository
import com.example.mpaz_neb.validacion.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Recuperación de contraseña en dos pasos:
 * 1. POST /api/auth/recuperar con el correo → el servidor genera un código de 6 dígitos.
 * 2. POST /api/auth/restablecer con el código y la contraseña nueva.
 */
class RecuperarClaveViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarClaveUiState())
    val uiState: StateFlow<RecuperarClaveUiState> = _uiState.asStateFlow()

    fun actualizarCorreo(valor: String) =
        _uiState.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun actualizarCodigo(valor: String) =
        _uiState.update {
            it.copy(codigo = valor.filter(Char::isDigit).take(6), errorCodigo = null, errorGeneral = null)
        }

    fun actualizarClaveNueva(valor: String) =
        _uiState.update { it.copy(claveNueva = valor, errorClave = null, errorGeneral = null) }

    fun actualizarConfirmacion(valor: String) =
        _uiState.update { it.copy(confirmacion = valor, errorConfirmacion = null, errorGeneral = null) }

    /** Paso 1: pide el código. */
    fun solicitarCodigo() {
        val estado = _uiState.value
        if (estado.enviando) return
        val errorCorreo = Validadores.validarCorreo(estado.correo)
        _uiState.update { it.copy(errorCorreo = errorCorreo, errorGeneral = null) }
        if (errorCorreo != null) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                val respuesta = repository.solicitarRecuperacion(estado.correo)
                _uiState.update {
                    it.copy(
                        enviando = false,
                        paso = PasoRecuperacion.RESTABLECER,
                        mensaje = respuesta.mensaje,
                        codigoDemo = respuesta.codigoDemo
                    )
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(enviando = false, errorGeneral = error.message ?: "No se pudo enviar la solicitud.")
                }
            }
        }
    }

    /** Paso 2: cambia la contraseña con el código. */
    fun restablecer() {
        val estado = _uiState.value
        if (estado.enviando) return
        val errorCodigo = Validadores.validarCodigoRecuperacion(estado.codigo)
        val errorClave = Validadores.validarClaveNueva(estado.claveNueva)
        val errorConfirmacion = Validadores.validarConfirmacion(estado.claveNueva, estado.confirmacion)
        _uiState.update {
            it.copy(
                errorCodigo = errorCodigo,
                errorClave = errorClave,
                errorConfirmacion = errorConfirmacion,
                errorGeneral = null
            )
        }
        if (errorCodigo != null || errorClave != null || errorConfirmacion != null) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                val mensaje = repository.restablecerClave(estado.correo, estado.codigo, estado.claveNueva)
                _uiState.update {
                    it.copy(enviando = false, terminado = true, mensaje = mensaje, claveNueva = "", confirmacion = "")
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(enviando = false, errorGeneral = error.message ?: "No se pudo cambiar la contraseña.")
                }
            }
        }
    }

    /** Vuelve al paso 1 (por ejemplo, para pedir un código nuevo). */
    fun volverAPedirCodigo() =
        _uiState.update {
            it.copy(paso = PasoRecuperacion.PEDIR_CODIGO, codigo = "", codigoDemo = null, mensaje = null, errorGeneral = null)
        }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                RecuperarClaveViewModel(UsuarioRepository(UsuarioSesionStore(aplicacion)))
            }
        }
    }
}
