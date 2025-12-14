package com.example.medisoftmobile.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * En esta clase agrupo todas las funciones relacionadas con fechas.
 *
 * La idea es no repetir formatos en cada Activity/Adapter
 * y asegurar que toda la app muestre las fechas de forma uniforme.
 *
 * Además, si mañana cambio el formato visual de las fechas,
 * solo modifico este archivo y toda la app se actualiza automáticamente.
 */
object DateUtils {

    /**
     * Formato de fecha/hora tal como lo recibo desde el backend (PHP).
     * Ejemplo típico: "2025-11-25 18:30:00".
     *
     * Este formato es estándar para bases de datos y APIs, así que lo
     * uso como punto de partida para todas las conversiones.
     */
    private val apiDateFormat =
        SimpleDateFormat(Constants.DATE_FORMAT_API, Locale.getDefault())

    /**
     * Formato corto pensado para mostrar fechas en listas (facturas, pagos, etc.).
     * Ejemplo: "25/11/2025".
     *
     * Este formato es más amigable para el usuario final.
     */
    private val displayDateFormat =
        SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY, Locale.getDefault())

    /**
     * Formato extendido para pantallas de detalle donde necesito más contexto.
     * Ejemplo: "25 de noviembre de 2025 18:30".
     *
     * Este formato lo uso para detalles de facturas o incidentes.
     */
    private val displayFullDateFormat =
        SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY_FULL, Locale.getDefault())

    /**
     * Convierte una fecha en formato API al formato breve de visualización.
     *
     * Si por alguna razón la fecha viene mal formateada o no puedo parsearla,
     * devuelvo directamente el texto original para evitar que la app falle.
     *
     * Esto es una forma segura de manejar datos inciertos que vienen del backend.
     */
    fun formatDateForDisplay(dateString: String): String {
        return try {
            val date = apiDateFormat.parse(dateString)
            displayDateFormat.format(date ?: Date())
        } catch (e: Exception) {
            // En caso de error, devuelvo lo que vino
            dateString
        }
    }

    /**
     * Convierte una fecha del backend a un formato más descriptivo.
     *
     * Ideal cuando muestro pantallas donde necesito precisión o contexto,
     * como la fecha de creación de un incidente o el vencimiento de una factura.
     */
    fun formatFullDateForDisplay(dateString: String): String {
        return try {
            val date = apiDateFormat.parse(dateString)
            displayFullDateFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }

    /**
     * Devuelvo el mes actual (1 a 12).
     *
     * Este tipo de helper me sirve para filtros, estadísticas o reportes.
     */
    fun getCurrentMonth(): Int {
        return Calendar.getInstance().get(Calendar.MONTH) + 1
    }

    /**
     * Devuelvo el año actual (por ejemplo, 2025).
     *
     * También lo uso para filtros, estadísticas o generación dinámica
     * de informes dentro de la app.
     */
    fun getCurrentYear(): Int {
        return Calendar.getInstance().get(Calendar.YEAR)
    }
}
