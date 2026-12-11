package com.example.mpaz_neb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mpaz_neb.data.local.UsuarioSesionStore
import com.example.mpaz_neb.model.PerfilUiState
import com.example.mpaz_neb.model.UsuarioSesion
import com.example.mpaz_neb.repository.UsuarioRepository
import com.example.mpaz_neb.validacion.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * "Mi perfil": la persona cambia su nombre visible y, si quiere, su contraseña
 * (confirmando la actual). PUT /api/usuarios/{id}/perfil.
 */
class PerfilViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private var usuario: UsuarioSesion? = null

    init {
        viewModelScope.launch {
            repository.usuarioActual.firstOrNull()?.let { actual ->
                usuario = actual
                _uiState.update {
                    it.copy(alias = actual.alias, correo = actual.correo, perfil = actual.perfil)
                }
            }
        }
    }

    fun actualizarAlias(valor: String) =
        _uiState.update { it.copy(alias = valor, errorAlias = null, errorGeneral = null, mensaje = null) }

    fun actualizarClaveActual(valor: String) =
        _uiState.update { it.copy(claveActual = valor, errorClaveActual = null, errorGeneral = null, mensaje = null) }

    fun actualizarClaveNueva(valor: String) =
        _uiState.update { it.copy(claveNueva = valor, errorClaveNueva = null, errorGeneral = null, mensaje = null) }

    fun actualizarConfirmacion(valor: String) =
        _uiState.update { it.copy(confirmacion = valor, errorConfirmacion = null, errorGeneral = null, mensaje = null) }

    /**
     * Si los campos de contraseña están vacíos, solo se cambia el nombre.
     * Si se escribe una contraseña nueva, se exige la actual y la confirmación.
     */
    fun guardar() {
        val estado = _uiState.value
        val actual = usuario ?: return
        if (estado.guardando) return

        val cambiaClave = estado.claveNueva.isNotEmpty() || estado.claveActual.isNotEmpty()
        val errorAlias = Validadores.validarAlias(estado.alias)
        val errorClaveActual = if (cambiaClave && estado.claveActual.isBlank()) {
            "Escribe tu contraseña actual."
        } else {
            null
        }
        val errorClaveNueva = if (cambiaClave) Validadores.validarClaveNueva(estado.claveNueva) else null
        val errorConfirmacion = if (cambiaClave) {
            Validadores.validarConfirmacion(estado.claveNueva, estado.confirmacion)
        } else {
            null
        }
        _uiState.update {
            it.copy(
                errorAlias = errorAlias,
                errorClaveActual = errorClaveActual,
                errorClaveNueva = errorClaveNueva,
                errorConfirmacion = errorConfirmacion,
                errorGeneral = null,
                mensaje = null
            )
        }
        if (listOf(errorAlias, errorClaveActual, errorClaveNueva, errorConfirmacion).any { it != null }) return

        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            try {
                val guardado = repository.actualizarPerfil(
                    usuario = actual,
                    alias = estado.alias,
                    claveActual = estado.claveActual.takeIf { cambiaClave },
                    claveNueva = estado.claveNueva.takeIf { cambiaClave }
                )
                usuario = guardado
                _uiState.update {
                    it.copy(
                        guardando = false,
                        alias = guardado.alias,
                        claveActual = "",
                        claveNueva = "",
                        confirmacion = "",
                        mensaje = if (cambiaClave) "Datos y contraseña actualizados." else "Datos actualizados."
                    )
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(guardando = false, errorGeneral = error.message ?: "No se pudo guardar el perfil.")
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                PerfilViewModel(UsuarioRepository(UsuarioSesionStore(aplicacion)))
            }
        }
    }
}
