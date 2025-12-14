package com.example.medisoftmobile.model

/**
 * Modelo genérico para manejar respuestas paginadas del backend.
 *
 * Uso esta clase cuando la API devuelve listas con paginación,
 * por ejemplo pagos o incidentes. La idea es no limitarme a una entidad,
 * sino poder usarla con cualquier tipo T (Pago, Factura, Incidente, etc.).
 */
data class PaginatedResponse<T>(

    /**
     * Lista de elementos de la página actual.
     * Puede ser una lista de pagos, facturas, incidentes, etc.
     */
    val data: List<T>,

    /**
     * Cantidad total de registros disponibles en el backend.
     */
    val total: Int,

    /**
     * Número de la página actual.
     */
    val page: Int,

    /**
     * Cantidad de elementos por página que definió el backend.
     */
    val per_page: Int
)
