package com.example.eduffixx.data.repository

import com.example.eduffixx.data.model.Ticket
import com.example.eduffixx.data.remote.RetrofitClient
import com.example.eduffixx.data.remote.TicketApiService
import com.example.eduffixx.data.remote.dto.EstadoTicketRequest
import com.example.eduffixx.data.remote.dto.toDto

class TicketRepository(
    private val apiService: TicketApiService = RetrofitClient.createTicketApiService()
) {

    suspend fun obtenerTickets(): Resultado<List<Ticket>> {
        return try {
            val response = apiService.obtenerTickets()
            if (response.isSuccessful && response.body() != null) {
                val tickets = response.body()!!.map { it.toDomain() }
                Resultado.Exito(tickets)
            } else {
                Resultado.Error("Error al cargar tickets (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun obtenerTicketPorId(id: Int): Resultado<Ticket> {
        return try {
            val response = apiService.obtenerTicketPorId(id)
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Ticket no encontrado (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun crearTicket(ticket: Ticket): Resultado<Ticket> {
        return try {
            val response = apiService.crearTicket(ticket.toDto())
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Error al crear el reporte (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun actualizarTicket(id: Int, ticket: Ticket): Resultado<Ticket> {
        return try {
            val response = apiService.actualizarTicket(id, ticket.toDto())
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Error al actualizar reporte (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun cambiarEstadoTicket(id: Int, nuevoEstado: String): Resultado<Ticket> {
        return try {
            val response = apiService.cambiarEstadoTicket(id, EstadoTicketRequest(nuevoEstado))
            if (response.isSuccessful && response.body() != null) {
                Resultado.Exito(response.body()!!.toDomain())
            } else {
                Resultado.Error("Error al cambiar estado (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }

    suspend fun eliminarTicket(id: Int): Resultado<Unit> {
        return try {
            val response = apiService.eliminarTicket(id)
            if (response.isSuccessful) {
                Resultado.Exito(Unit)
            } else {
                Resultado.Error("Error al eliminar reporte (${response.code()})", response.code())
            }
        } catch (e: Exception) {
            Resultado.Error(e.localizedMessage ?: "Error de conexión con el servidor")
        }
    }
}
