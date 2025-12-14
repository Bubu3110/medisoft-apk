package com.example.medisoftmobile.model

/**
 * Modelo con la info de cada pago.
 *
 * Representa un pago realizado por el usuario, ya sea por
 * MercadoPago o transferencia manual. Los datos vienen del
 * endpoint pagos.php o historial_pagos.php.
 *
 * Campos principales:
 *   - id: identificador único del pago
 *   - factura_id: ID de la factura que se pagó
 *   - usuario_id: ID del usuario que hizo el pago
 *   - monto_pagado: cuánto pagó (puede diferir del total si pagó parcial)
 *   - metodo_pago: "mercadopago", "transferencia", etc.
 *   - fecha_pago: cuándo se realizó el pago
 *   - comprobante_path: ruta del comprobante si subió uno (transferencia)
 *   - referencia_externa: ID de MercadoPago o alias usado
 *   - estado: "aprobado", "pendiente", "rechazado"
 *   - fecha_aprobacion: cuándo se aprobó (null si está pendiente)
 *
 * Campos de la factura asociada (para mostrar en el historial):
 *   - factura_numero: número de la factura
 *   - factura_total: monto total de la factura
 *   - factura_vencimiento: fecha de vencimiento de la factura
 *
 *
 */
data class Pago(
    val id: Int,
    val factura_id: Int,
    val usuario_id: Int,
    val monto_pagado: Double,
    val metodo_pago: String,
    val fecha_pago: String,
    val comprobante_path: String?,
    val referencia_externa: String?,
    val estado: String,
    val fecha_aprobacion: String?,
    val factura_numero: String?,
    val factura_total: Double?,
    val factura_vencimiento: String?
)