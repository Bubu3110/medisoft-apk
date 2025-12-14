package com.example.medisoftmobile.utils

/**
 * En este archivo centralizo TODAS las constantes globales de la app Medisoft Mobile.
 *
 * La idea es tener un solo lugar donde vivo configuraciones importantes como:
 *  - La URL base de mi API (Hostinger)
 *  - Flags de debug para activar logs
 *  - Claves usadas en SharedPreferences (manejo de sesión)
 *  - Formatos de fecha estandarizados
 *
 * Esto me evita tener valores “duros” repartidos por todo el código,
 * y hace mucho más fácil mantener la aplicación.
 */
object Constants {

    // ===============================================================
    //  API / BACKEND
    // ===============================================================

    /**
     * URL base de mi API en Hostinger.
     *
     * Importante:
     *  - Debe terminar SIEMPRE con "/"
     *  - En el resto de la app solo agrego la ruta del endpoint, ejemplo:
     *        login.php, register.php, listar_incidentes.php, etc.
     *
     * En el hosting, la ruta real es:
     *   public_html/medisoft_api/api/medisoft_api/
     *
     * Esta constante me permite cambiar toda la app a otro servidor
     * modificando UNA sola línea.
     */
    const val BASE_URL = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/"

    /**
     * Flag para activar/desactivar logs de debugging.
     *
     * Cuando estoy en desarrollo lo dejo en TRUE para ver logs detallados.
     * En producción siempre debería ir en FALSE.
     */
    const val IS_DEBUG = true


    // ===============================================================
    //  SHARED PREFERENCES (manejo de sesión)
    // ===============================================================

    /**
     * Nombre del archivo de SharedPreferences donde guardo la sesión del usuario.
     * Acá adentro guardo token, id, nombre, email, etc.
     */
    const val PREF_NAME = "medisoft_prefs"

    /** Token JWT (o similar) que devuelve el backend al loguear. */
    const val KEY_TOKEN = "jwt_token"

    /**
     * ID del usuario logueado.
     * Mantengo la clave “usuario_id” igual que en la API y la base de datos
     * para que todo sea consistente.
     */
    const val KEY_USER_ID = "usuario_id"

    /** Nombre del usuario que muestro en Home y Perfil. */
    const val KEY_NOMBRE = "nombre"

    /** Email del usuario actual. */
    const val KEY_EMAIL = "email"

    /** Rol (cliente, admin, soporte, etc.) */
    const val KEY_ROL = "rol"


    // ===============================================================
    //  PAGINACIÓN
    // ===============================================================

    /**
     * Cantidad de incidentes que cargo por página.
     * Esto sirve cuando implemente listas largas que cargan por partes.
     */
    const val INCIDENTE_PAGE_SIZE = 20


    // ===============================================================
    //  FORMATOS DE FECHA
    // ===============================================================

    /**
     * Formato con el que la API (PHP) me devuelve fechas completas.
     * Ejemplo: 2025-05-22 14:30:00
     */
    const val DATE_FORMAT_API = "yyyy-MM-dd HH:mm:ss"

    /**
     * Formato simple para mostrar fechas en listas (facturas, pagos).
     * Ejemplo: 22/05/2025
     */
    const val DATE_FORMAT_DISPLAY = "dd/MM/yyyy"

    /**
     * Formato extendido para pantallas de detalle.
     * Ejemplo: 22 de mayo de 2025 14:30
     */
    const val DATE_FORMAT_DISPLAY_FULL = "dd 'de' MMMM 'de' yyyy HH:mm"
}
