package com.example.eduffixx.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.eduffixx.data.model.Usuario

@Dao
interface UsuarioDAO {
    @Insert
    suspend fun registrar(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE rut = :rut AND contrasena = :contrasena LIMIT 1")
    suspend fun iniciar(rut: String, contrasena: String): Usuario?
}
