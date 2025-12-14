package com.example.medisoftmobile.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad local de pagos.
 *
 * Esta tabla la uso como cache offline del historial de pagos del usuario.
 * Cada campo respeta el formato snake_case porque la tabla local imita
 * directamente la estructura que devuelve la API.
 */
@Entity(tableName = "pagos")
data class PagoEntity(

    /**
     * ID del pago. Es la clave primaria tanto en el backend como en Room.
     * Me sirve para identificar y reemplazar registros sin duplicarlos.
     */
    @PrimaryKey val id: Int,

    /**
     * ID del usuario al que pertenece este pago.
     */
    val usuario_id: Int,

    /**
     * ID de la factura asociada a este pago.
     */
    val factura_id: Int,

    /**
     * Monto que pagó el usuario.
     */
    val monto_pagado: Double,

    /**
     * Método de pago (ej: "mercadopago", "transferencia", etc.).
     */
    val metodo_pago: String,

    /**
     * Fecha en la que se realizó el pago (formato ISO).
     */
    val fecha_pago: String,

    /**
     * Ruta o URL del comprobante, si el usuario subió uno.
     */
    val comprobante_path: String?,

    /**
     * Estado del pago (aprobado, rechazado, pendiente…).
     */
    val estado: String,

    /**
     * Campo opcional por si el backend guarda una referencia externa:
     * por ejemplo un ID de transacción de MercadoPago.
     */
    val referencia_externa: String?,

    /**
     * Fechas de auditoría para mantener consistencia con la API,
     * aunque localmente no las use mucho.
     */
    val created_at: String? = null,
    val updated_at: String? = null
)
