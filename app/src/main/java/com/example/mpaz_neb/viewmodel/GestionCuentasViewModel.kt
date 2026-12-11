package com.example.mpaz_neb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mpaz_neb.model.CuentaUsuario
import com.example.mpaz_neb.model.GestionCuentasUiState
import com.example.mpaz_neb.model.PerfilUsuario
import com.example.mpaz_neb.repository.CuentasRepository
import com.example.mpaz_neb.validacion.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * "Gestión de cuentas" (solo Administrador): lista las cuentas (GET), crea (POST),
 * activa/desactiva (PUT) y elimina (DELETE) contra ms-usuarios.
 */
class GestionCuentasViewModel(
    private val repository: CuentasRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GestionCuentasUiState())
    val uiState: StateFlow<GestionCuentasUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val cuentas = repository.listar()
                _uiState.update { it.copy(cuentas = cuentas, cargando = false) }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update { it.copy(cargando = false, error = error.message ?: "No se pudieron cargar las cuentas.") }
            }
        }
    }

    // ---- Activar / desactivar ----

    fun cambiarEstado(cuenta: CuentaUsuario, activa: Boolean) {
        if (_uiState.value.procesandoId != null) return
        _uiState.update { it.copy(procesandoId = cuenta.id) }
        viewModelScope.launch {
            try {
                val actualizada = repository.cambiarEstado(cuenta, activa)
                _uiState.update { estado ->
                    estado.copy(
                        procesandoId = null,
                        cuentas = estado.cuentas.map { if (it.id == actualizada.id) actualizada else it },
                        mensaje = if (activa) "Cuenta de ${cuenta.alias} activada." else "Cuenta de ${cuenta.alias} desactivada."
                    )
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update { it.copy(procesandoId = null, mensaje = error.message ?: "No se pudo cambiar el estado.") }
            }
        }
    }

    // ---- Eliminar con confirmación ----

    fun pedirEliminar(cuenta: CuentaUsuario) = _uiState.update { it.copy(cuentaAEliminar = cuenta) }

    fun cancelarEliminar() = _uiState.update { it.copy(cuentaAEliminar = null) }

    fun confirmarEliminar() {
        val cuenta = _uiState.value.cuentaAEliminar ?: return
        _uiState.update { it.copy(cuentaAEliminar = null, procesandoId = cuenta.id) }
        viewModelScope.launch {
            try {
                repository.eliminar(cuenta.id)
                _uiState.update { estado ->
                    estado.copy(
                        procesandoId = null,
                        cuentas = estado.cuentas.filterNot { it.id == cuenta.id },
                        mensaje = "Cuenta de ${cuenta.alias} eliminada."
                    )
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                _uiState.update { it.copy(procesandoId = null, mensaje = error.message ?: "No se pudo eliminar la cuenta.") }
            }
        }
    }

    // ---- Formulario de cuenta nueva ----

    fun abrirFormulario() = _uiState.update {
        it.copy(
            formularioAbierto = true, alias = "", correo = "", clave = "",
            perfil = PerfilUsuario.ASISTENTE, errorAlias = null, errorCorreo = null, errorClave = null
        )
    }

    fun cerrarFormulario() = _uiState.update { it.copy(formularioAbierto = false) }

    fun actualizarAlias(valor: String) = _uiState.update { it.copy(alias = valor, errorAlias = null) }

    fun actualizarCorreo(valor: String) = _uiState.update { it.copy(correo = valor, errorCorreo = null) }

    fun actualizarClave(valor: String) = _uiState.update { it.copy(clave = valor, errorClave = null) }

    fun actualizarPerfil(perfil: PerfilUsuario) = _uiState.update { it.copy(perfil = perfil) }

    fun crearCuenta() {
        val estado = _uiState.value
        if (estado.guardando) return
        val errorAlias = Validadores.validarAlias(estado.alias)
        val errorCorreo = Validadores.validarCorreo(estado.correo)
        val errorClave = Validadores.validarClaveNueva(estado.clave)
        _uiState.update { it.copy(errorAlias = errorAlias, errorCorreo = errorCorreo, errorClave = errorClave) }
        if (errorAlias != null || errorCorreo != null || errorClave != null) return

        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            try {
                val nueva = repository.crear(estado.alias, estado.correo, estado.clave, estado.perfil)
                _uiState.update {
                    it.copy(
                        guardando = false,
                        formularioAbierto = false,
                        cuentas = it.cuentas + nueva,
                        mensaje = "Cuenta de ${nueva.alias} creada."
                    )
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                // El error del servidor (por ejemplo, correo repetido) se muestra en el campo correo
                _uiState.update { it.copy(guardando = false, errorCorreo = error.message ?: "No se pudo crear la cuenta.") }
            }
        }
    }

    fun limpiarMensaje() = _uiState.update { it.copy(mensaje = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { GestionCuentasViewModel(CuentasRepository()) }
        }
    }
}
