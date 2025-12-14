package com.example.medisoftmobile.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de Factura que recibo directamente desde mi API en Laravel.
 *
 * Cada objeto representa una factura del cliente.
 * Mantengo los mismos nombres que vienen desde el backend usando @SerializedName
 * para asegurar que Retrofit lo mapee correctamente.
 */
data class Factura(

    /** ID interno de la factura. Lo uso para navegar a los detalles y descargar PDF. */
    @SerializedName("id")
    val id: Int,

    /** Cliente asociado a la factura (en mi caso siempre es el usuario logueado). */
    @SerializedName("cliente_id")
    val clienteId: Int,

    /** Número o código de la factura. */
    @SerializedName("numero")
    val numero: String,

    /** Monto total de la factura. */
    @SerializedName("monto")
    val monto: Double,

    /** Estado actual: pagada, adeudada, futura o vencida. */
    @SerializedName("estado")
    val estado: EstadoFactura,

    /** Fecha en la que se emitió la factura. */
    @SerializedName("fecha_emision")
    val fechaEmision: String,

    /** Fecha límite de pago. */
    @SerializedName("vencimiento")
    val vencimiento: String,

    /** Descripción opcional que puede enviar el backend. */
    @SerializedName("descripcion")
    val descripcion: String? = null,

    /** URL para descargar el PDF de la factura. */
    @SerializedName("pdf_url")
    val pdfUrl: String? = null,

    /** Timestamps opcionales que conserva el backend. */
    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)

/**
 * Enum con los posibles estados de una factura.
 * Uso las anotaciones @SerializedName para mapear los valores tal cual
 * los devuelve mi API en formato string.
 */
enum class EstadoFactura {
    @SerializedName("pagada")
    PAGADA,

    @SerializedName("adeudada")
    ADEUDADA,

    @SerializedName("futura")
    FUTURA,

    @SerializedName("vencida")
    VENCIDA
}
