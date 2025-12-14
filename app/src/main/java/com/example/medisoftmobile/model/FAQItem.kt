package com.example.medisoftmobile.model

/**
 * Modelo para las preguntas frecuentes (FAQ).
 *
 * Cada ítem representa una pregunta con su respuesta que muestro
 * en la sección de Ayuda. Las ordeno según el campo "orden".
 *
 * Campos:
 *   - id: identificador único de la pregunta
 *   - pregunta: el texto de la pregunta que muestro al usuario
 *   - respuesta: la respuesta que se expande al tocar la pregunta
 *   - orden: posición en la lista (para mostrar en orden lógico)
 *
 *
 */
data class FaqItem(
    val id: Int,
    val pregunta: String,
    val respuesta: String,
    val orden: Int
)