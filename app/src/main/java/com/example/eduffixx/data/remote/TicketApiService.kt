package com.example.eduffixx.data.remote

import com.example.eduffixx.data.remote.dto.EstadoTicketRequest
import com.example.eduffixx.data.remote.dto.TicketDto
import retrofit2.Response
import retrofit2.http.*

interface TicketApiService {

    @GET("api/tickets")
    suspend fun obtenerTickets(
        @Query("creadoPor") creadoPor: String? = null
    ): Response<List<TicketDto>>

    @GET("api/tickets/{id}")
    suspend fun obtenerTicketPorId(@Path("id") id: Int): Response<TicketDto>

    @POST("api/tickets")
    suspend fun crearTicket(
        @Body ticket: TicketDto,
        @Header("X-Rol") rol: String,
        @Header("X-Rut") rut: String
    ): Response<TicketDto>

    @PUT("api/tickets/{id}")
    suspend fun actualizarTicket(@Path("id") id: Int, @Body ticket: TicketDto): Response<TicketDto>

    @PATCH("api/tickets/{id}/estado")
    suspend fun cambiarEstadoTicket(
        @Path("id") id: Int,
        @Body estadoRequest: EstadoTicketRequest,
        @Header("X-Rol") rol: String,
        @Header("X-Rut") rut: String
    ): Response<TicketDto>

    @DELETE("api/tickets/{id}")
    suspend fun eliminarTicket(
        @Path("id") id: Int,
        @Header("X-Rol") rol: String,
        @Header("X-Rut") rut: String
    ): Response<Unit>
}
