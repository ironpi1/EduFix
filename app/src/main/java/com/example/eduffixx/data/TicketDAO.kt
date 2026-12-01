package com.example.eduffixx.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.eduffixx.data.model.Ticket

@Dao
interface TicketDAO {
    @Insert
    suspend fun insertar(ticket: Ticket)

    @Query("SELECT * FROM tickets ORDER BY id DESC")
    suspend fun listar(): List<Ticket>

    @Query("UPDATE tickets SET estado = :nuevoEstado WHERE id = :id")
    suspend fun actualizarEstado(id: Int, nuevoEstado: String)

    @Query("DELETE FROM tickets WHERE id = :id")
    suspend fun eliminar(id: Int)
}
