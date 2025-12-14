package com.example.medisoftmobile.ui.ayuda

/**
 * Modelo simple para representar cada slide del carrusel de Ayuda.
 *
 * Este modelo forma parte exclusivamente de la capa de UI.
 * Lo utilizo para mostrar información visual y descriptiva en el carrusel
 * que aparece en la pantalla de Ayuda.
 *
 * Cada slide incluye:
 *  - una imagen (referencia a un drawable local),
 *  - un título breve,
 *  - y un texto descriptivo relacionado con alguna sección de la app.
 *
 * Este modelo se utiliza cuando el contenido del carrusel es fijo
 * (por ejemplo, tips o explicaciones que no necesitan cargarse desde la API).
 *
 * En el caso de Medisoft, también tengo la versión remota (AyudaSlideRemote),
 * que representa los mismos datos pero cargados dinámicamente desde el backend.
 */
data class AyudaSlide(
    val imagenRes: Int,       // ID del recurso drawable que se usa como ícono/imagen del slide
    val titulo: String,       // Título corto que aparece en el slide
    val descripcion: String   // Texto explicativo que brinda contexto o instrucciones
)
