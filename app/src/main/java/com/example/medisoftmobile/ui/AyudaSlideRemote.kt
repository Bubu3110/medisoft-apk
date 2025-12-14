package com.example.medisoftmobile.ui.ayuda

/**
 * Modelo para los slides del carrusel de ayuda con imágenes remotas.
 *
 * A diferencia de AyudaSlide (que usa imágenes locales en drawables),
 * este modelo representa los datos que vienen desde el backend a través
 * del endpoint ayuda.php. Por eso, en lugar de un recurso drawable,
 * acá trabajo con una URL de imagen.
 *
 * El backend define el contenido del carrusel, por lo que puedo
 * actualizar títulos, descripciones e imágenes sin necesidad de
 * publicar una nueva versión de la app.
 *
 * Campos:
 *  - id: Identificador del slide enviado por el servidor.
 *  - titulo: Texto principal que se muestra en el carrusel.
 *  - descripcion: Explicación o detalle del slide.
 *  - imagenUrl: URL de la imagen remota a mostrar en el carrusel.
 *  - orden: Indica la posición en la que debe mostrarse cada slide.
 *
 * Este modelo se utiliza junto con el adapter AyudaCarruselAdapter
 * cuando los slides provienen de contenido dinámico cargado desde la API.
 */
data class AyudaSlideRemote(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val imagenUrl: String,
    val orden: Int
)
