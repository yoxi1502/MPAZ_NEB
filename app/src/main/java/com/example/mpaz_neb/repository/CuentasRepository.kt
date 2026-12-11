package com.example.mpaz_neb.repository

import com.example.mpaz_neb.data.model.EditarCuentaDto
import com.example.mpaz_neb.data.model.NuevaCuentaDto
import com.example.mpaz_neb.data.model.aCuenta
import com.example.mpaz_neb.data.remote.RetrofitInstance
import com.example.mpaz_neb.data.remote.UsuariosApi
import com.example.mpaz_neb.data.remote.exigirExito
import com.example.mpaz_neb.data.remote.llamarServidor
import com.example.mpaz_neb.model.CuentaUsuario
import com.example.mpaz_neb.model.PerfilUsuario

/**
 * "Gestión de cuentas" del Administrador: CRUD completo contra ms-usuarios
 * (GET, POST, PUT y DELETE de /api/usuarios).
 */
class CuentasRepository(
    private val api: UsuariosApi = RetrofitInstance.usuariosApi
) {

    suspend fun listar(): List<CuentaUsuario> =
        llamarServidor { api.listar().map { it.aCuenta() } }

    suspend fun crear(alias: String, correo: String, clave: String, perfil: PerfilUsuario): CuentaUsuario =
        llamarServidor {
            api.crear(NuevaCuentaDto(alias.trim(), correo.trim(), clave, perfil)).aCuenta()
        }

    /** Activa o desactiva una cuenta (por ejemplo, una recién registrada). */
    suspend fun cambiarEstado(cuenta: CuentaUsuario, activa: Boolean): CuentaUsuario =
        llamarServidor {
            api.actualizar(cuenta.id, EditarCuentaDto(cuenta.alias, cuenta.perfil, activa)).aCuenta()
        }

    /** Cambia el perfil (rol) de una cuenta. */
    suspend fun cambiarPerfil(cuenta: CuentaUsuario, perfil: PerfilUsuario): CuentaUsuario =
        llamarServidor {
            api.actualizar(cuenta.id, EditarCuentaDto(cuenta.alias, perfil, cuenta.activa)).aCuenta()
        }

    suspend fun eliminar(id: Long) {
        llamarServidor { api.eliminar(id).exigirExito() }
    }
}
