package com.example.medisoftmobile.model

/**
 * Modelo que representa una fila de la tabla `chatbot_mensajes`
 * del backend.
 *
 * Esta estructura la uso para reconstruir el historial del chatbot.
 * Cada fila representa un mensaje enviado por el usuario y,
 * opcionalmente, la respuesta generada por el bot.
 */
data class ChatbotConversacion(
    val id: Int,
    val usuarioId: Int,
    val mensajeUsuario: String,
    val respuestaBot: String?,
    val fechaEnvio: String,
    val leido: Int,
    val canal: String,
    val mensajeIdExterno: String?,
    val error: Int
)

/**
 * A partir de una fila del chatbot, genero uno o dos mensajes de chat.
 *
 * Lo hago así para facilitar la visualización en el RecyclerView:
 * - Siempre agrego el mensaje del usuario.
 * - Si el bot respondió, agrego el mensaje del bot.
 *
 * Esto me permite transformar directamente las respuestas del backend
 * al formato que usa la interfaz gráfica.
 */
fun ChatbotConversacion.toChatMessages(): List<ChatMessage> {
    val lista = mutableListOf<ChatMessage>()

    // Mensaje del usuario
    lista.add(
        ChatMessage(
            id = id,
            usuarioId = usuarioId,
            text = mensajeUsuario,
            isUser = true,
            fechaEnvio = fechaEnvio,
            mostrarMenu = false  // ✅ NUEVO
        )
    )

    // Mensaje del bot (si existe)
    if (!respuestaBot.isNullOrBlank()) {
        lista.add(
            ChatMessage(
                id = id,
                usuarioId = usuarioId,
                text = respuestaBot,
                isUser = false,
                fechaEnvio = fechaEnvio,
                mostrarMenu = false  // ✅ NUEVO - En historial no mostramos menú
            )
        )
    }

    return lista
}

/**
 * Convierto toda la lista de conversaciones en una lista de mensajes
 * lista para mostrar en pantalla.
 *
 * Uso `flatMap` porque cada fila puede generar 1 o 2 mensajes.
 * Ordeno por id para asegurar que el historial quede consistente.
 */
fun List<ChatbotConversacion>.toChatMessageList(): List<ChatMessage> {
    return this
        .flatMap { it.toChatMessages() }
        .sortedBy { it.id }
}