package com.example.eduffixx.data.repository

import com.example.eduffixx.data.local.dao.UsuarioLocalDao
import com.example.eduffixx.data.local.entity.UsuarioLocal
import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.remote.RetrofitClient
import com.example.eduffixx.data.remote.UsuarioApiService
import com.example.eduffixx.data.remote.dto.CambiarContrasenaRequest
import com.example.eduffixx.data.remote.dto.LoginRequest
import com.example.eduffixx.data.remote.dto.RecuperarContrasenaRequest
import com.example.eduffixx.data.remote.dto.toDto

class UsuarioRepository(
    private val usuarioLocalDao: UsuarioLocalDao,
    private val apiService: UsuarioApiService = RetrofitClient.createUsuarioApiService()
) {

    suspend fun login(rut: String, contrasena: String, hayInternet: Boolean): Resultado<Usuario> {
        if (hayInternet) {
            try {
                val response = apiService.login(LoginRequest(rut, contrasena))
                if (response.isSuccessful && response.body() != null) {
                    val usuarioDomain = response.body()!!.toDomain()
                    // Guardar cache local en Room para login offline posterior
                    usuarioLocalDao.cerrarTodasLasSesiones()
                    usuarioLocalDao.guardarUsuario(
                        UsuarioLocal(
                            rut = usuarioDomain.rut,
                            nombre = usuarioDomain.nombre,
                            contrasena = usuarioDomain.contrasena,
                            rol = usuarioDomain.rol,
                            esSesionActiva = true
                        )
                    )
                    return Resultado.Exito(usuarioDomain)
                }
            } catch (e: Exception) {
                // Si falla la red, intentar login offline como fallback
            }
        }

        // Login Offline contra cache de Room
        val usuarioCache = usuarioLocalDao.buscarPorRutYContrasena(rut, contrasena)
        return if (usuarioCache != null) {
            usuarioLocalDao.cerrarTodasLasSesiones()
            usuarioLocalDao.activarSesion(rut)
            Resultado.Exito(usuarioCache.toDomain())
        } else {
            Resultado.Error(
                if (hayInternet) "RUT o contraseña incorrectos"
                else "Sin conexión: Solo usuarios que hayan iniciado sesión previamente en este dispositivo pueden ingresar offline."
            )
        }
    }

    suspend fun registrar(usuario: Usuario, hayInternet: Boolean): Resultado<Usuario> {
        if (!hayInternet) {
            return Resultado.Error("Se requiere conexión a Internet para registrar una nueva cuenta.")
        }

        return try {
            val response = apiService.registrar(usuario.toDto())
            if (response.isSuccessful && response.body() != null) {
                val usuarioRegistrado = response.body()!!.toDomain()
                usuarioLocalDao.cerrarTodasLasSesiones()
                usuarioLocalDao.guardarUsuario(
                    UsuarioLocal(
                        rut = usuarioRegistrado.rut,
                        nombre = usuarioRegistrado.nombre,
                        contrasena = usuarioRegistrado.contrasena,
                        rol = usuarioRegistrado.rol,
                        esSesionActiva = true
                    )
                )
                Resultado.Exito(usuarioRegistrado)
            } else {
                Resultado.Error("Error al registrar usuario (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun actualizarPerfil(rut: String, usuario: Usuario): Resultado<Usuario> {
        return try {
            val response = apiService.actualizarPerfil(rut, usuario.toDto())
            if (response.isSuccessful && response.body() != null) {
                val actualizado = response.body()!!.toDomain()
                usuarioLocalDao.guardarUsuario(
                    UsuarioLocal(
                        rut = actualizado.rut,
                        nombre = actualizado.nombre,
                        contrasena = actualizado.contrasena,
                        rol = actualizado.rol,
                        esSesionActiva = true
                    )
                )
                Resultado.Exito(actualizado)
            } else {
                Resultado.Error("Error al actualizar perfil (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun obtenerSesionGuardada(): Usuario? {
        return usuarioLocalDao.obtenerSesionActiva()?.toDomain()
    }

    suspend fun cerrarSesion() {
        usuarioLocalDao.cerrarTodasLasSesiones()
    }

    suspend fun recuperarContrasena(rut: String, hayInternet: Boolean): Resultado<String> {
        if (!hayInternet) {
            return Resultado.Error("Requiere conexión a Internet para recuperar la contraseña.")
        }
        return try {
            val response = apiService.recuperarContrasena(RecuperarContrasenaRequest(rut))
            val cuerpo = response.body()
            if (response.isSuccessful && cuerpo != null) {
                Resultado.Exito(cuerpo.contrasenaTemporal)
            } else {
                val mensaje = when (response.code()) {
                    404 -> "No existe un usuario con ese RUT"
                    else -> "Error al recuperar la contraseña (${response.code()})"
                }
                Resultado.Error(mensaje, response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun cambiarContrasena(
        rut: String,
        contrasenaActual: String,
        contrasenaNueva: String,
        hayInternet: Boolean
    ): Resultado<Usuario> {
        if (!hayInternet) {
            return Resultado.Error("Requiere conexión a Internet para cambiar la contraseña.")
        }
        return try {
            val response = apiService.cambiarContrasena(
                rut,
                CambiarContrasenaRequest(contrasenaActual, contrasenaNueva)
            )
            val cuerpo = response.body()
            if (response.isSuccessful && cuerpo != null) {
                val actualizado = cuerpo.toDomain().copy(
                    contrasena = contrasenaNueva,
                    debeCambiarContrasena = false
                )
                // Se actualiza la cache para que el login offline use la nueva clave.
                usuarioLocalDao.guardarUsuario(
                    UsuarioLocal(
                        rut = actualizado.rut,
                        nombre = actualizado.nombre,
                        contrasena = contrasenaNueva,
                        rol = actualizado.rol,
                        esSesionActiva = true
                    )
                )
                Resultado.Exito(actualizado)
            } else {
                val mensaje = when (response.code()) {
                    401 -> "La contraseña actual no coincide"
                    400 -> "La nueva contraseña debe tener al menos 8 caracteres"
                    404 -> "Usuario no encontrado"
                    else -> "Error al cambiar la contraseña (${response.code()})"
                }
                Resultado.Error(mensaje, response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun listarUsuarios(hayInternet: Boolean, rolAdmin: String): Resultado<List<Usuario>> {
        if (!hayInternet) {
            return Resultado.Error("Se requiere conexión a Internet para gestionar usuarios.")
        }
        return try {
            val response = apiService.listarUsuarios(rolAdmin)
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.map { it.toDomain() })
            } else {
                val mensaje = if (response.code() == 403) "Sin permisos para ver usuarios" else "Error al listar usuarios (${response.code()})"
                Resultado.Error(mensaje, response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun cambiarRolUsuario(rut: String, nuevoRol: String, hayInternet: Boolean, rolAdmin: String): Resultado<Usuario> {
        if (!hayInternet) {
            return Resultado.Error("Se requiere conexión a Internet para cambiar roles.")
        }
        return try {
            val response = apiService.cambiarRol(rut, mapOf("rol" to nuevoRol), rolAdmin)
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                val mensaje = when (response.code()) {
                    403 -> "Sin permisos para cambiar roles"
                    400 -> "Rol inválido"
                    404 -> "Usuario no encontrado"
                    else -> "Error al cambiar rol (${response.code()})"
                }
                Resultado.Error(mensaje, response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }
}
