package com.example.eduffixx.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.eduffixx.data.local.dao.TicketLocalDao
import com.example.eduffixx.data.local.dao.UsuarioLocalDao
import com.example.eduffixx.data.local.entity.TicketLocal
import com.example.eduffixx.data.local.entity.UsuarioLocal

@Database(
    entities = [TicketLocal::class, UsuarioLocal::class],
    version = 2, // se sube versión por agregar creadoPor a tickets_locales
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ticketLocalDao(): TicketLocalDao
    abstract fun usuarioLocalDao(): UsuarioLocalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "eduffix_offline.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
