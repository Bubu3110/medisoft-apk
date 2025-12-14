package com.example.medisoftmobile.model

/**
 * Respuesta completa que devuelve el endpoint ayuda.php.
 *
 * El backend me devuelve dos listas en un solo JSON:
 *   - carrusel: los ítems del carrusel de ayuda (imágenes/slides)
 *   - faq: las preguntas frecuentes con sus respuestas
 *
 * Así cargo toda la pantalla de Ayuda con una sola llamada a la API.
 *
 *
 */
data class AyudaResponse(
    val carrusel: List<AyudaItem>,
    val faq: List<FaqItem>
)