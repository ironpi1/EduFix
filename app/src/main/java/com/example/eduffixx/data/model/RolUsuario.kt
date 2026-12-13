package com.example.eduffixx.data.model

/**
 * Jerarquía de roles del sistema (POO: herencia + polimorfismo).
 * RolUsuario es la clase base; cada rol es un object que hereda de ella
 * y sobrescribe los métodos con sus propios permisos.
 */
sealed class RolUsuario(val nombre: String) {

    abstract fun puedeCrearTicket(): Boolean
    abstract fun puedeVerTodosLosTickets(): Boolean
    abstract fun puedeCambiarEstado(): Boolean
    abstract fun puedeEliminarTicket(): Boolean
    abstract fun puedeGestionarUsuarios(): Boolean
    abstract fun puedeVerResumen(): Boolean
    abstract fun descripcion(): String

    object Solicitante : RolUsuario("SOLICITANTE") {
        override fun puedeCrearTicket(): Boolean = true
        override fun puedeVerTodosLosTickets(): Boolean = false
        override fun puedeCambiarEstado(): Boolean = false
        override fun puedeEliminarTicket(): Boolean = false
        override fun puedeGestionarUsuarios(): Boolean = false
        override fun puedeVerResumen(): Boolean = false
        override fun descripcion(): String = "Docente o funcionario. Puede crear y ver sus propios reportes."
    }

    object Mantenimiento : RolUsuario("MANTENIMIENTO") {
        override fun puedeCrearTicket(): Boolean = false
        override fun puedeVerTodosLosTickets(): Boolean = true
        override fun puedeCambiarEstado(): Boolean = true
        override fun puedeEliminarTicket(): Boolean = false
        override fun puedeGestionarUsuarios(): Boolean = false
        override fun puedeVerResumen(): Boolean = false
        override fun descripcion(): String = "Personal de mantenimiento. Ve todos los reportes y cambia su estado."
    }

    object Supervisor : RolUsuario("SUPERVISOR") {
        override fun puedeCrearTicket(): Boolean = false
        override fun puedeVerTodosLosTickets(): Boolean = true
        override fun puedeCambiarEstado(): Boolean = true
        override fun puedeEliminarTicket(): Boolean = false
        override fun puedeGestionarUsuarios(): Boolean = false
        override fun puedeVerResumen(): Boolean = true
        override fun descripcion(): String = "Inspector o coordinador. Ve todos los reportes, cambia estado y revisa resumen."
    }

    object Administrador : RolUsuario("ADMINISTRADOR") {
        override fun puedeCrearTicket(): Boolean = true
        override fun puedeVerTodosLosTickets(): Boolean = true
        override fun puedeCambiarEstado(): Boolean = true
        override fun puedeEliminarTicket(): Boolean = true
        override fun puedeGestionarUsuarios(): Boolean = true
        override fun puedeVerResumen(): Boolean = true
        override fun descripcion(): String = "Administrador. Control total: tickets y gestión de usuarios."
    }

    companion object {
        // Convierte el texto (del backend/Room) al objeto de rol.
        // Si llega algo desconocido, usa Solicitante por defecto (manejo seguro con try/catch).
        fun desdeString(texto: String?): RolUsuario {
            return try {
                when (texto?.trim()?.uppercase()) {
                    "SOLICITANTE" -> Solicitante
                    "MANTENIMIENTO" -> Mantenimiento
                    "SUPERVISOR" -> Supervisor
                    "ADMINISTRADOR" -> Administrador
                    else -> throw IllegalArgumentException("Rol desconocido: $texto")
                }
            } catch (e: IllegalArgumentException) {
                Solicitante
            }
        }
    }
}
