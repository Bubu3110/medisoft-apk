package com.example.medisoftmobile.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo genérico para las respuestas de la API de Medisoft.
 *
 * El PHP me puede devolver varias variantes, por ejemplo:
 *
 *  1) Respuesta clásica:
 *     {
 *       "ok": true,
 *       "message": "texto para mostrar",
 *       "data": { ... }  // objeto o lista
 *     }
 *
 *  2) Respuesta de algunos scripts nuevos:
 *     {
 *       "success": true,
 *       "message": "texto...",
 *       "cliente": { ... }
 *     }
 *
 * Con @SerializedName + alternate me cubro para ambas formas
 * sin tener que duplicar modelos.
 */
data class ApiResponse<T>(

    // Acepto "ok" o "success" como bandera de éxito
    @SerializedName(value = "ok", alternate = ["success"])
    val ok: Boolean?,

    // Mensaje opcional que siempre quiero mostrar en la UI
    val message: String? = null,

    // El payload real puede venir como "data" o "cliente"
    @SerializedName(value = "data", alternate = ["cliente"])
    val data: T? = null
)
