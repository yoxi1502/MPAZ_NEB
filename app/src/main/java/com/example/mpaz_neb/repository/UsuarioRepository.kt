package com.example.mpaz_neb.repository

import com.example.mpaz_neb.data.local.UsuarioSesionStore
import com.example.mpaz_neb.data.model.LoginDto
import com.example.mpaz_neb.data.model.PerfilDto
import com.example.mpaz_neb.data.model.RecuperacionDto
import com.example.mpaz_neb.data.model.RecuperarClaveDto
import com.example.mpaz_neb.data.model.RegistroDto
import com.example.mpaz_neb.data.model.RestablecerClaveDto
import com.example.mpaz_neb.data.model.aUsuarioSesion
import com.example.mpaz_neb.data.remote.RetrofitInstance
import com.example.mpaz_neb.data.remote.UsuariosApi
import com.example.mpaz_neb.data.remote.llamarServidor
import com.example.mpaz_neb.model.UsuarioSesion
import kotlinx.coroutines.flow.Flow

/**
 * Cuenta propia del equipo pedagógico contra el microservicio ms-usuarios:
 * login, registro, recuperación de contraseña y "Mi perfil".
 * La contraseña se verifica y se cifra en el servidor (BCrypt).
 * Si el login es correcto, el usuario se recuerda en el dispositivo (DataStore).
 */
class UsuarioRepository(
    private val local: UsuarioSesionStore,
    private val api: UsuariosApi = RetrofitInstance.usuariosApi
) {

    val usuarioActual: Flow<UsuarioSesion?> = local.usuario

    suspend fun iniciarSesion(correo: String, clave: String): UsuarioSesion {
        val usuario = llamarServidor {
            api.login(LoginDto(correo = correo.trim(), clave = clave)).aUsuarioSesion()
        }
        local.guardar(usuario)
        return usuario
    }

    suspend fun cerrarSesion() {
        local.limpiar()
    }

    /** Crea una cuenta de asistente que queda pendiente hasta que el administrador la active. */
    suspend fun registrar(alias: String, correo: String, clave: String) {
        llamarServidor {
            api.registrar(RegistroDto(alias = alias.trim(), correo = correo.trim(), clave = clave))
        }
    }

    /** Pide el código para restablecer la contraseña. */
    suspend fun solicitarRecuperacion(correo: String): RecuperacionDto =
        llamarServidor { api.recuperarClave(RecuperarClaveDto(correo.trim())) }

    /** Cambia la contraseña con el código recibido; devuelve el mensaje del servidor. */
    suspend fun restablecerClave(correo: String, codigo: String, claveNueva: String): String =
        llamarServidor {
            api.restablecerClave(RestablecerClaveDto(correo.trim(), codigo.trim(), claveNueva)).mensaje
        }

    /**
     * "Mi perfil": guarda el nombre (y la contraseña, si se cambia) en el servidor
     * y actualiza el usuario recordado en el dispositivo.
     */
    suspend fun actualizarPerfil(
        usuario: UsuarioSesion,
        alias: String,
        claveActual: String? = null,
        claveNueva: String? = null
    ): UsuarioSesion {
        val actualizado = llamarServidor {
            api.actualizarPerfil(
                usuario.id,
                PerfilDto(alias = alias.trim(), claveActual = claveActual, claveNueva = claveNueva)
            ).aUsuarioSesion()
        }.copy(ultimoAcceso = usuario.ultimoAcceso)
        local.guardar(actualizado)
        return actualizado
    }
}
