package com.example.eduffixx.data.remote

import com.example.eduffixx.data.remote.dto.CambiarContrasenaRequest
import com.example.eduffixx.data.remote.dto.LoginRequest
import com.example.eduffixx.data.remote.dto.RecuperarContrasenaRequest
import com.example.eduffixx.data.remote.dto.RecuperarContrasenaResponse
import com.example.eduffixx.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.*

interface UsuarioApiService {

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @POST("api/usuarios")
    suspend fun registrar(@Body usuario: UsuarioDto): Response<UsuarioDto>

    @POST("api/usuarios/recuperar")
    suspend fun recuperarContrasena(@Body request: RecuperarContrasenaRequest): Response<RecuperarContrasenaResponse>

    @PUT("api/usuarios/{rut}/contrasena")
    suspend fun cambiarContrasena(
        @Path("rut") rut: String,
        @Body request: CambiarContrasenaRequest
    ): Response<UsuarioDto>

    @GET("api/usuarios/{rut}")
    suspend fun obtenerPorRut(@Path("rut") rut: String): Response<UsuarioDto>

    @PUT("api/usuarios/{rut}")
    suspend fun actualizarPerfil(@Path("rut") rut: String, @Body usuario: UsuarioDto): Response<UsuarioDto>

    @DELETE("api/usuarios/{rut}")
    suspend fun eliminarPerfil(@Path("rut") rut: String): Response<Unit>

    @GET("api/usuarios")
    suspend fun listarUsuarios(
        @Header("X-Rol") rol: String
    ): Response<List<UsuarioDto>>

    @PUT("api/usuarios/{rut}/rol")
    suspend fun cambiarRol(
        @Path("rut") rut: String,
        @Body body: Map<String, String>,
        @Header("X-Rol") rol: String
    ): Response<UsuarioDto>
}
