package com.example.mpaz_neb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mpaz_neb.data.local.UsuarioSesionStore
import com.example.mpaz_neb.model.RegistroUiState
import com.example.mpaz_neb.repository.UsuarioRepository
import com.example.mpaz_neb.validacion.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Formulario "Crear cuenta": valida cada campo con [Validadores] y envía
 * POST /api/auth/registro. La cuenta queda pendiente hasta que el administrador la active.
 */
class RegistroViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun actualizarAlias(valor: String) =
        _uiState.update { it.copy(alias = valor, errorAlias = null, errorGeneral = null) }

    fun actualizarCorreo(valor: String) =
        _uiState.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun actualizarClave(valor: String) =
        _uiState.update { it.copy(clave = valor, errorClave = null, errorGeneral = null) }

    fun actualizarConfirmacion(valor: String) =
        _uiState.update { it.copy(confirmacion = valor, errorConfirmacion = null, errorGeneral = null) }

    fun registrar() {
        val estado = _uiState.value
        if (estado.enviando) return

        val errorAlias = Validadores.validarAlias(estado.alias)
        val errorCorreo = Validadores.validarCorreo(estado.correo)
        val errorClave = Validadores.validarClaveNueva(estado.clave)
        val errorConfirmacion = Validadores.validarConfirmacion(estado.clave, estado.confirmacion)
        _uiState.update {
            it.copy(
                errorAlias = errorAlias,
                errorCorreo = errorCorreo,
                errorClave = errorClave,
                errorConfirmacion = errorConfirmacion,
                errorGeneral = null
            )
        }
        if (listOf(errorAlias, errorCorreo, errorClave, errorConfirmacion).any { it != null }) return

        _uiState.update { it.copy(enviando = true) }
        viewModelScope.launch {
            try {
                repository.registrar(estado.alias, estado.correo, estado.clave)
                _uiState.update {
                    it.copy(enviando = false, registrada = true, clave = "", confirmacion = "")
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(enviando = false, errorGeneral = error.message ?: "No se pudo crear la cuenta.")
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                RegistroViewModel(UsuarioRepository(UsuarioSesionStore(aplicacion)))
            }
        }
    }
}
