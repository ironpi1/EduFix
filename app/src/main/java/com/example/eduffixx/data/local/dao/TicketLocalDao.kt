package com.example.eduffixx.data.local.dao

import androidx.room.*
import com.example.eduffixx.data.local.entity.TicketLocal
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketLocalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(ticket: TicketLocal): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLista(tickets: List<TicketLocal>)

    @Update
    suspend fun actualizar(ticket: TicketLocal)

    @Query("SELECT * FROM tickets_locales WHERE syncEstado != 'PENDIENTE_ELIMINAR' ORDER BY localId DESC")
    fun obtenerTodosFlow(): Flow<List<TicketLocal>>

    @Query("SELECT * FROM tickets_locales WHERE syncEstado != 'PENDIENTE_ELIMINAR' ORDER BY localId DESC")
    suspend fun obtenerTodos(): List<TicketLocal>

    @Query("SELECT * FROM tickets_locales WHERE syncEstado != 'PENDIENTE_ELIMINAR' AND creadoPor = :creadoPor ORDER BY localId DESC")
    fun obtenerPorCreadorFlow(creadoPor: String): Flow<List<TicketLocal>>

    @Query("SELECT * FROM tickets_locales WHERE syncEstado != 'SINCRONIZADO'")
    suspend fun obtenerPendientes(): List<TicketLocal>

    @Query("SELECT * FROM tickets_locales WHERE localId = :localId LIMIT 1")
    suspend fun obtenerPorLocalId(localId: Int): TicketLocal?

    @Query("SELECT * FROM tickets_locales WHERE remoteId = :remoteId LIMIT 1")
    suspend fun obtenerPorRemoteId(remoteId: Int): TicketLocal?

    @Query("DELETE FROM tickets_locales WHERE localId = :localId")
    suspend fun borrarPorLocalId(localId: Int)

    @Query("DELETE FROM tickets_locales WHERE remoteId = :remoteId")
    suspend fun borrarPorRemoteId(remoteId: Int)

    @Query("DELETE FROM tickets_locales WHERE syncEstado = 'SINCRONIZADO'")
    suspend fun borrarSincronizados()
}
