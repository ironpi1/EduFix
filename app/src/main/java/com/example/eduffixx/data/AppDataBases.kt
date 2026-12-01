package com.example.eduffixx.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.model.Usuario

@Database(entities = [Ticket::class, Usuario::class], version = 1)
abstract class AppDataBases : RoomDatabase() {
    abstract fun ticketDao(): TicketDAO
    abstract fun usuarioDao(): UsuarioDAO
}
