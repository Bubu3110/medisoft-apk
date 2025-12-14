package com.example.medisoftmobile.model

/**
 * Modelo de incidente que devuelve listar_incidentes.php.
 *
 * Representa un reclamo, consulta o solicitud que el usuario
 * cargó desde la app. El backend me devuelve todos estos campos.
 *
 * Campos:
 *   - id: identificador único del incidente
 *   - cliente_id: ID del cliente (obra social/prepaga) si aplica
 *   - usuario_id: ID del usuario que creó el incidente
 *   - titulo: título corto del incidente
 *   - motivo: motivo principal (ej: "Facturación", "Cobertura")
 *   - tipo: tipo de incidente (ej: "Reclamo", "Consulta", "Solicitud")
 *   - descripcion: detalle completo del problema
 *   - adjunto_path: ruta del archivo adjunto (puede ser null)
 *   - estado: estado actual (ej: "abierto", "en_proceso", "cerrado")
 *   - asignado_a: nombre del empleado asignado (puede ser null)
 *   - fecha_creacion: cuándo se creó el incidente
 *   - fecha_cierre: cuándo se cerró (null si sigue abierto)
 *
 *
 */
data class Incidente(
    val id: Int,
    val cliente_id: Int?,
    val usuario_id: Int,
    val titulo: String,
    val motivo: String,
    val tipo: String,
    val descripcion: String,
    val adjunto_path: String?,
    val estado: String,
    val asignado_a: String?,
    val fecha_creacion: String?,
    val fecha_cierre: String?
)