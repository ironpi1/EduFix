package com.example.eduffixx.data.repository

import com.example.eduffixx.data.local.dao.TicketLocalDao
import com.example.eduffixx.data.local.entity.SyncEstado
import com.example.eduffixx.data.local.entity.TicketLocal
import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.RetrofitClient
import com.example.eduffixx.data.remote.TicketApiService
import com.example.eduffixx.data.remote.dto.EstadoTicketRequest
import com.example.eduffixx.data.remote.dto.toDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TicketRepository(
    private val ticketLocalDao: TicketLocalDao,
    private val apiService: TicketApiService = RetrofitClient.createTicketApiService()
) {

    private val syncMutex = Mutex()

    // La UI siempre observa Room (Offline-First).
    // Si se entrega creadoPor, filtra solo los tickets de ese usuario.
    fun obtenerTicketsFlow(creadoPor: String? = null): Flow<List<Ticket>> {
        val flow = if (creadoPor != null) {
            ticketLocalDao.obtenerPorCreadorFlow(creadoPor)
        } else {
            ticketLocalDao.obtenerTodosFlow()
        }
        return flow.map { lista -> lista.map { it.toDomain() } }
    }

    suspend fun sincronizarConServidor(hayInternet: Boolean, rutUsuario: String = "", rolUsuario: String = "") {
        if (!hayInternet) return

        syncMutex.withLock {
            try {
                // 1. Enviar cambios pendientes locales hacia el backend
                sincronizarPendientes(rutUsuario, rolUsuario)

                // 2. Refrescar desde el backend hacia Room
                val response = apiService.obtenerTickets()
                if (response.isSuccessful && response.body() != null) {
                    val ticketsRemotos = response.body()!!
                    ticketLocalDao.borrarSincronizados()
                    ticketLocalDao.insertarLista(ticketsRemotos.map { dto ->
                        TicketLocal(
                            remoteId = dto.id,
                            titulo = dto.titulo,
                            ubicacion = dto.ubicacion,
                            descripcion = dto.descripcion,
                            estado = dto.estado,
                            imagenUri = dto.imagenUri,
                            creadoPor = dto.creadoPor,
                            syncEstado = SyncEstado.SINCRONIZADO.name
                        )
                    })
                }
            } catch (_: Exception) {
                // Si falla la red durante refresco, los datos locales permanecen en Room
            }
        }
    }

    private suspend fun sincronizarPendientes(rutUsuario: String, rolUsuario: String) {
        val pendientes = ticketLocalDao.obtenerPendientes()
        for (item in pendientes) {
            try {
                when (item.syncEstado) {
                    SyncEstado.PENDIENTE_CREAR.name -> {
                        val ticketDto = Ticket(
                            id = 0,
                            titulo = item.titulo,
                            ubicacion = item.ubicacion,
                            descripcion = item.descripcion,
                            estado = item.estado,
                            imagenUri = item.imagenUri,
                            creadoPor = item.creadoPor
                        ).toDto()

                        val res = apiService.crearTicket(ticketDto, rolUsuario, rutUsuario)
                        if (res.isSuccessful && res.body() != null) {
                            val creadoRemoto = res.body()!!
                            ticketLocalDao.actualizar(
                                item.copy(
                                    remoteId = creadoRemoto.id,
                                    syncEstado = SyncEstado.SINCRONIZADO.name
                                )
                            )
                        }
                    }

                    SyncEstado.PENDIENTE_ACTUALIZAR.name -> {
                        item.remoteId?.let { rId ->
                            val res = apiService.cambiarEstadoTicket(
                                rId,
                                EstadoTicketRequest(item.estado),
                                rolUsuario,
                                rutUsuario
                            )
                            if (res.isSuccessful) {
                                ticketLocalDao.actualizar(item.copy(syncEstado = SyncEstado.SINCRONIZADO.name))
                            }
                        }
                    }

                    SyncEstado.PENDIENTE_ELIMINAR.name -> {
                        if (item.remoteId != null) {
                            val res = apiService.eliminarTicket(item.remoteId, rolUsuario, rutUsuario)
                            if (res.isSuccessful || res.code() == 404) {
                                ticketLocalDao.borrarPorLocalId(item.localId)
                            }
                        } else {
                            ticketLocalDao.borrarPorLocalId(item.localId)
                        }
                    }
                }
            } catch (_: Exception) {
                // Se reintentará en el próximo ciclo de sincronización
            }
        }
    }

    suspend fun crearTicket(ticket: Ticket, hayInternet: Boolean, rutUsuario: String, rolUsuario: String): Resultado<Unit> {
        val ticketLocal = TicketLocal(
            titulo = ticket.titulo,
            ubicacion = ticket.ubicacion,
            descripcion = ticket.descripcion,
            estado = ticket.estado,
            imagenUri = ticket.imagenUri,
            creadoPor = ticket.creadoPor ?: rutUsuario,
            syncEstado = if (hayInternet) SyncEstado.SINCRONIZADO.name else SyncEstado.PENDIENTE_CREAR.name
        )

        val localIdInserted = ticketLocalDao.insertar(ticketLocal).toInt()

        if (hayInternet) {
            try {
                val response = apiService.crearTicket(ticket.toDto(), rolUsuario, rutUsuario)
                if (response.isSuccessful && response.body() != null) {
                    val creado = response.body()!!
                    val itemConRemoteId = ticketLocal.copy(
                        localId = localIdInserted,
                        remoteId = creado.id,
                        syncEstado = SyncEstado.SINCRONIZADO.name
                    )
                    ticketLocalDao.actualizar(itemConRemoteId)
                    return Resultado.Exito(Unit)
                } else {
                    ticketLocalDao.actualizar(
                        ticketLocal.copy(
                            localId = localIdInserted,
                            syncEstado = SyncEstado.PENDIENTE_CREAR.name
                        )
                    )
                }
            } catch (_: Exception) {
                ticketLocalDao.actualizar(
                    ticketLocal.copy(
                        localId = localIdInserted,
                        syncEstado = SyncEstado.PENDIENTE_CREAR.name
                    )
                )
            }
        }

        return Resultado.Exito(Unit)
    }

    suspend fun cambiarEstadoTicket(id: Int, nuevoEstado: String, hayInternet: Boolean, rutUsuario: String, rolUsuario: String) {
        val local = ticketLocalDao.obtenerPorRemoteId(id) ?: ticketLocalDao.obtenerPorLocalId(id)
        if (local != null) {
            val estaSincronizado = local.syncEstado == SyncEstado.SINCRONIZADO.name
            val nuevoSyncEstado = if (hayInternet || !estaSincronizado) local.syncEstado else SyncEstado.PENDIENTE_ACTUALIZAR.name

            val actualizado = local.copy(estado = nuevoEstado, syncEstado = nuevoSyncEstado)
            ticketLocalDao.actualizar(actualizado)

            if (hayInternet && local.remoteId != null) {
                try {
                    val res = apiService.cambiarEstadoTicket(
                        local.remoteId,
                        EstadoTicketRequest(nuevoEstado),
                        rolUsuario,
                        rutUsuario
                    )
                    if (res.isSuccessful) {
                        ticketLocalDao.actualizar(actualizado.copy(syncEstado = SyncEstado.SINCRONIZADO.name))
                    }
                } catch (_: Exception) {
                    ticketLocalDao.actualizar(actualizado.copy(syncEstado = SyncEstado.PENDIENTE_ACTUALIZAR.name))
                }
            }
        }
    }

    suspend fun eliminarTicket(id: Int, hayInternet: Boolean, rutUsuario: String, rolUsuario: String) {
        val local = ticketLocalDao.obtenerPorRemoteId(id) ?: ticketLocalDao.obtenerPorLocalId(id)
        if (local != null) {
            if (local.syncEstado == SyncEstado.PENDIENTE_CREAR.name && local.remoteId == null) {
                ticketLocalDao.borrarPorLocalId(local.localId)
                return
            }

            if (hayInternet && local.remoteId != null) {
                try {
                    val res = apiService.eliminarTicket(local.remoteId, rolUsuario, rutUsuario)
                    if (res.isSuccessful || res.code() == 404) {
                        ticketLocalDao.borrarPorLocalId(local.localId)
                        return
                    }
                } catch (_: Exception) {
                    // Fallback a cola local
                }
            }

            ticketLocalDao.actualizar(local.copy(syncEstado = SyncEstado.PENDIENTE_ELIMINAR.name))
        }
    }
}
