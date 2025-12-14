package com.example.medisoftmobile.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

/**
 * En esta clase agrupo utilidades para trabajar con imágenes en la app.
 *
 * La idea es mantener toda la lógica repetitiva de imágenes en un solo lugar:
 *  - Conversión a Base64 (para enviar al backend)
 *  - Conversión desde Base64 (para mostrar)
 *  - Redimensionar imágenes antes de subirlas
 *
 * De esta forma no tengo código duplicado en Activities o ViewModels.
 */
object ImageUtils {

    /**
     * Convierto un Bitmap a una cadena Base64.
     *
     * Esto lo uso cuando necesito enviar imágenes al backend:
     * incidentes, perfil con foto, comprobantes, etc.
     *
     * @param bitmap Imagen original capturada desde la cámara o galería.
     * @param quality Nivel de compresión JPEG (0..100).
     *                Uso 80 porque baja muchísimo el peso
     *                sin una pérdida visible para el usuario.
     */
    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 80): String {

        // Primero creo un buffer temporal donde voy a escribir los bytes compressos.
        val outputStream = ByteArrayOutputStream()

        // Comprimir el Bitmap al formato JPEG con la calidad indicada.
        // Esto reduce el tamaño del archivo antes de enviarlo al servidor.
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)

        // Convierto todo ese stream en un array de bytes.
        val byteArray = outputStream.toByteArray()

        // Finalmente codifico esos bytes en Base64.
        // Esta cadena es ideal para enviar por parámetros POST.
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    /**
     * Convierto una cadena Base64 en un Bitmap para mostrar en pantalla.
     *
     * @param base64String Cadena generada por el backend o almacenada localmente.
     * @return Bitmap listo para usar en un ImageView, o null si no se pudo decodificar.
     */
    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            // Decodifico la cadena Base64 a un array de bytes.
            val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)

            // Convierto los bytes en un Bitmap listo para mostrar.
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)

        } catch (e: Exception) {
            // Si el formato está mal o llega corrupto, simplemente devuelvo null
            // para evitar que la app se rompa.
            null
        }
    }

    /**
     * Redimensiono un Bitmap de manera proporcionada.
     *
     * Esto es clave antes de enviarlo al backend para evitar archivos gigantes.
     * Mantengo proporciones para que la imagen no se deforme.
     *
     * @param bitmap Imagen original.
     * @param maxWidth Ancho máximo permitido.
     * @param maxHeight Alto máximo permitido.
     */
    fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        // Si la imagen ya es más chica que los límites definidos,
        // directamente la devuelvo tal cual. Nada que optimizar.
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }

        // Calculo el factor de escala respetando la relación de aspecto.
        // De esta forma la imagen no queda estirada ni achatada.
        val ratio = minOf(
            maxWidth.toFloat() / width,
            maxHeight.toFloat() / height
        )

        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        // Devuelvo el bitmap redimensionado.
        // El flag "true" aplica un filtro para mejorar la calidad.
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}
