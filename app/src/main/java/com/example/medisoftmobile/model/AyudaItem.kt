package com.example.medisoftmobile.model

/**
 * Modelo de un ítem del carrusel de ayuda.
 *
 * Cada ítem representa una tarjeta/slide que muestro en la pantalla
 * de Ayuda. Puede tener imagen o solo texto dependiendo del contenido.
 *
 * Campos:
 *   - id: identificador único del ítem
 *   - titulo: título que muestro en grande
 *   - descripcion: texto explicativo debajo del título
 *   - imagenUrl: URL de la imagen (puede ser null si no tiene)
 *   - orden: posición en el carrusel (para ordenar)
 *
 *
 */
data class AyudaItem(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val imagenUrl: String?,
    val orden: Int
)