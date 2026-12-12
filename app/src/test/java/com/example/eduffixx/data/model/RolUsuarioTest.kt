package com.example.eduffixx.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolUsuarioTest {

    @Test
    fun `desdeString convierte roles validos`() {
        assertEquals(RolUsuario.Solicitante, RolUsuario.desdeString("SOLICITANTE"))
        assertEquals(RolUsuario.Mantenimiento, RolUsuario.desdeString("MANTENIMIENTO"))
        assertEquals(RolUsuario.Supervisor, RolUsuario.desdeString("SUPERVISOR"))
        assertEquals(RolUsuario.Administrador, RolUsuario.desdeString("ADMINISTRADOR"))
    }

    @Test
    fun `desdeString acepta minusculas y espacios`() {
        assertEquals(RolUsuario.Solicitante, RolUsuario.desdeString(" solicitante "))
    }

    @Test
    fun `desdeString con rol invalido devuelve Solicitante por defecto`() {
        assertEquals(RolUsuario.Solicitante, RolUsuario.desdeString("ROL_FALSO"))
        assertEquals(RolUsuario.Solicitante, RolUsuario.desdeString(null))
    }

    @Test
    fun `solicitante tiene permisos correctos`() {
        val rol = RolUsuario.Solicitante
        assertTrue(rol.puedeCrearTicket())
        assertFalse(rol.puedeVerTodosLosTickets())
        assertFalse(rol.puedeCambiarEstado())
        assertFalse(rol.puedeEliminarTicket())
        assertFalse(rol.puedeGestionarUsuarios())
        assertFalse(rol.puedeVerResumen())
    }

    @Test
    fun `mantenimiento tiene permisos correctos`() {
        val rol = RolUsuario.Mantenimiento
        assertFalse(rol.puedeCrearTicket())
        assertTrue(rol.puedeVerTodosLosTickets())
        assertTrue(rol.puedeCambiarEstado())
        assertFalse(rol.puedeEliminarTicket())
        assertFalse(rol.puedeGestionarUsuarios())
        assertFalse(rol.puedeVerResumen())
    }

    @Test
    fun `supervisor tiene permisos correctos`() {
        val rol = RolUsuario.Supervisor
        assertFalse(rol.puedeCrearTicket())
        assertTrue(rol.puedeVerTodosLosTickets())
        assertTrue(rol.puedeCambiarEstado())
        assertFalse(rol.puedeEliminarTicket())
        assertFalse(rol.puedeGestionarUsuarios())
        assertTrue(rol.puedeVerResumen())
    }

    @Test
    fun `administrador tiene permisos correctos`() {
        val rol = RolUsuario.Administrador
        assertTrue(rol.puedeCrearTicket())
        assertTrue(rol.puedeVerTodosLosTickets())
        assertTrue(rol.puedeCambiarEstado())
        assertTrue(rol.puedeEliminarTicket())
        assertTrue(rol.puedeGestionarUsuarios())
        assertTrue(rol.puedeVerResumen())
    }

    @Test
    fun `cada rol entrega nombre y descripcion`() {
        val roles = listOf(
            RolUsuario.Solicitante,
            RolUsuario.Mantenimiento,
            RolUsuario.Supervisor,
            RolUsuario.Administrador
        )
        roles.forEach { rol ->
            assertTrue(rol.nombre.isNotBlank())
            assertTrue(rol.descripcion().isNotBlank())
        }
    }
}
