package com.example.medisoftmobile.model

/**
 * Modelo para cada mensaje del chat (chatbot).
 *
 * Representa un mensaje individual en la conversación entre
 * el usuario y el bot de ayuda.
 *
 * Campos:
 *   - id: identificador único del mensaje (puede ser null si es nuevo)
 *   - usuarioId: ID del usuario que está chateando
 *   - text: contenido del mensaje
 *   - fechaEnvio: fecha y hora en que se envió (formato ISO)
 *   - isUser: true si lo escribió el usuario, false si es del bot
 *   - mostrarMenu: si es true, muestro opciones/botones debajo del mensaje
 *
 *
 */
data class ChatMessage(
    val id: Int? = null,
    val usuarioId: Int,
    val text: String,
    val fechaEnvio: String?,
    val isUser: Boolean,
    val mostrarMenu: Boolean = false
)