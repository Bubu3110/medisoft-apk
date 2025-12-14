package com.example.medisoftmobile.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

/**
 * En esta clase concentro toda la lógica para chequear
 * si el dispositivo tiene conexión a Internet.
 *
 * La idea es no repetir esta validación en cada Activity o Repository,
 * sino tener una función única, clara y probada que me diga si la app
 * puede comunicarse con el servidor.
 */
object NetworkUtils {

    /**
     * Verifico si hay una red disponible (WiFi, datos móviles o ethernet).
     *
     * Esta función la uso antes de hacer peticiones a la API para:
     *  - Evitar errores innecesarios cuando no hay Internet.
     *  - Mostrar mensajes claros al usuario (por ejemplo: "Sin conexión").
     *  - Mejorar la experiencia general de uso de la app.
     */
    fun isNetworkAvailable(context: Context): Boolean {

        // Obtengo el servicio de conectividad del sistema.
        // Con esto puedo consultar el estado actual de la red.
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            // A partir de Android 6.0 (API 23) uso NetworkCapabilities,
            // que es la forma moderna y recomendada de verificar conexiones.
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

            // Verifico si la red activa es WiFi, datos móviles o ethernet.
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)

        } else {

            // Para versiones más antiguas uso activeNetworkInfo,
            // que está deprecado pero sigue siendo necesario para compatibilidad.
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo

            // Devuelvo true solo si está conectada.
            networkInfo?.isConnected == true
        }
    }
}
