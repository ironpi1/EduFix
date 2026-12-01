package com.example.eduffixx.data.repository

import com.example.eduffixx.data.model.Usuario
import com.example.eduffixx.data.remote.RetrofitClient
import com.example.eduffixx.data.remote.UsuarioApiService
import com.example.eduffixx.data.remote.dto.LoginRequest
import com.example.eduffixx.data.remote.dto.toDto

class UsuarioRepository(
    private val apiService: UsuarioApiService = RetrofitClient.createUsuarioApiService()
) {

    suspend fun login(rut: String, contrasena: String): Resultado<Usuario> {
        return try {
            val response = apiService.login(LoginRequest(rut, contrasena))
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Error al iniciar sesión (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun registrar(usuario: Usuario): Resultado<Usuario> {
        return try {
            val response = apiService.registrar(usuario.toDto())
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Error al registrar usuario (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun obtenerPorRut(rut: String): Resultado<Usuario> {
        return try {
            val response = apiService.obtenerPorRut(rut)
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Usuario no encontrado (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun actualizarPerfil(rut: String, usuario: Usuario): Resultado<Usuario> {
        return try {
            val response = apiService.actualizarPerfil(rut, usuario.toDto())
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Error al actualizar perfil (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun eliminarPerfil(rut: String): Resultado<Unit> {
        return try {
            val response = apiService.eliminarPerfil(rut)
            if (response.isSuccessful) {
                Resultado.Exito(Unit)
            } else {
                Resultado.Error("Error al eliminar cuenta (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }
}
