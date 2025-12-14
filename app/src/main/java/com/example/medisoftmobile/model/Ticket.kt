package com.example.medisoftmobile.model

/**
 * Modelo que uso para representar un ticket de soporte.
 *
 * Este objeto lo utilizo tanto para mostrar la lista de tickets del usuario,
 * como para manejar la creación y actualización del estado del ticket.
 * A diferencia del Incidente, este modelo es más estructurado y con prioridad.
 */
data class Ticket(

    /** ID único del ticket generado en el backend. */
    val id: Int,

    /** Título breve que describe el problema. */
    val titulo: String,

    /** Descripción detallada del inconveniente o consulta. */
    val descripcion: String,

    /**
     * Estado actual del ticket.
     * Uso un enum porque me permite manejar la UI con mayor seguridad
     * y evitar errores de strings sueltos.
     */
    val estado: EstadoTicket,

    /**
     * Prioridad del ticket.
     * Esto me permite diferenciar visualmente si un problema es leve,
     * intermedio o urgente.
     */
    val prioridad: PrioridadTicket,

    /** ID del usuario que generó el ticket. */
    val usuarioId: Int,

    /** Fecha en la que se creó el ticket. */
    val fechaCreacion: String,

    /**
     * Fecha de la última actualización.
     * Puede ser null si el ticket todavía no tuvo movimiento.
     */
    val fechaActualizacion: String?
)

/**
 * Posibles estados del ticket.
 * Los uso para colorear la UI y para filtrar la lista de soporte.
 */
enum class EstadoTicket {
    ABIERTO,
    EN_PROCESO,
    CERRADO
}

/**
 * Niveles de prioridad que puede asignar el usuario o el sistema.
 */
enum class PrioridadTicket {
    BAJA,
    MEDIA,
    ALTA
}
