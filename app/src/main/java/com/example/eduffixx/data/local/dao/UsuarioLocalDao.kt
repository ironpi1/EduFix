package com.example.eduffixx.data.local.dao

import androidx.room.*
import com.example.eduffixx.data.local.entity.UsuarioLocal

@Dao
interface UsuarioLocalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarUsuario(usuario: UsuarioLocal)

    @Query("SELECT * FROM usuarios_locales WHERE rut = :rut AND contrasena = :contrasena LIMIT 1")
    suspend fun buscarPorRutYContrasena(rut: String, contrasena: String): UsuarioLocal?

    @Query("SELECT * FROM usuarios_locales WHERE esSesionActiva = 1 LIMIT 1")
    suspend fun obtenerSesionActiva(): UsuarioLocal?

    @Query("UPDATE usuarios_locales SET esSesionActiva = 0")
    suspend fun cerrarTodasLasSesiones()

    @Query("UPDATE usuarios_locales SET esSesionActiva = 1 WHERE rut = :rut")
    suspend fun activarSesion(rut: String)
}
