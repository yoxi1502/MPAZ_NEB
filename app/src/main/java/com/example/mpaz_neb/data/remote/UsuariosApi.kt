package com.example.mpaz_neb.data.remote

import com.example.mpaz_neb.data.model.EditarCuentaDto
import com.example.mpaz_neb.data.model.LoginDto
import com.example.mpaz_neb.data.model.MensajeDto
import com.example.mpaz_neb.data.model.NuevaCuentaDto
import com.example.mpaz_neb.data.model.PerfilDto
import com.example.mpaz_neb.data.model.RecuperacionDto
import com.example.mpaz_neb.data.model.RecuperarClaveDto
import com.example.mpaz_neb.data.model.RegistroDto
import com.example.mpaz_neb.data.model.RestablecerClaveDto
import com.example.mpaz_neb.data.model.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio ms-usuarios (puerto 8083). */
interface UsuariosApi {

    // ---- Acceso (/api/auth) ----

    // POST /api/auth/login → 200 con la cuenta, 401 clave incorrecta, 403 cuenta desactivada
    @POST("api/auth/login")
    suspend fun login(@Body credenciales: LoginDto): UsuarioDto

    // POST /api/auth/registro → 201 cuenta pendiente de activación, 409 correo repetido
    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroDto): UsuarioDto

    // POST /api/auth/recuperar → 200 con el código de 6 dígitos (vence en 15 minutos)
    @POST("api/auth/recuperar")
    suspend fun recuperarClave(@Body datos: RecuperarClaveDto): RecuperacionDto

    // POST /api/auth/restablecer → 200 contraseña cambiada, 409 código inválido o vencido
    @POST("api/auth/restablecer")
    suspend fun restablecerClave(@Body datos: RestablecerClaveDto): MensajeDto

    // ---- Mi perfil ----

    // PUT /api/usuarios/{id}/perfil → 200 con la cuenta, 409 contraseña actual incorrecta
    @PUT("api/usuarios/{id}/perfil")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilDto): UsuarioDto

    // ---- Gestión de cuentas (Administrador) ----

    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioDto>

    @POST("api/usuarios")
    suspend fun crear(@Body cuenta: NuevaCuentaDto): UsuarioDto

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body cuenta: EditarCuentaDto): UsuarioDto

    // DELETE responde 204 sin cuerpo; 409 si es el último administrador activo
    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
