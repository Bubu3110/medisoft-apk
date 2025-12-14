package com.example.medisoftmobile.network

import com.example.medisoftmobile.utils.Constants
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit que utilizo para comunicar la app con el backend de Medisoft.
 *
 * En este objeto centralizo toda la configuración relacionada con la red:
 *
 * - La URL base de mi API (Constants.BASE_URL)
 * - Los interceptores que necesito para cada request
 *       * AuthInterceptor → agrega token y headers
 *       * HttpLoggingInterceptor → me muestra el detalle de las llamadas HTTP cuando estoy en debug
 * - Los timeouts para evitar que una request quede colgada
 * - El convertidor Gson para transformar JSON ↔ objetos Kotlin automáticamente
 *
 * Al manejar todo desde acá, garantizo que toda la comunicación HTTP
 * de la app sea consistente y fácil de mantener.
 */
object RetrofitClient {

    /**
     * Instancia única de ApiService.
     *
     * Uso "by lazy" para crear la instancia solo una vez.
     * A partir de la primera vez, se reutiliza siempre la misma implementación.
     * Esto mejora el rendimiento y evita crear múltiples clientes innecesarios.
     */
    val instance: ApiService by lazy {

        // Interceptor que registra el tráfico HTTP.
        // Lo activo solo si IS_DEBUG = true para evitar exponer información sensible en producción.
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (Constants.IS_DEBUG) {
                HttpLoggingInterceptor.Level.BODY   // Me muestra todo: headers, body, etc.
            } else {
                HttpLoggingInterceptor.Level.NONE   // Producción → sin logs para mayor seguridad
            }
        }

        // Configuración del cliente HTTP (OkHttp)
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)     // Log de request/response (solo debug)
            .addInterceptor(AuthInterceptor)        // Interceptor que agrega el token si lo tengo
            .connectTimeout(30, TimeUnit.SECONDS)   // Tiempo máximo para conectar
            .readTimeout(30, TimeUnit.SECONDS)      // Tiempo máximo leyendo respuesta
            .writeTimeout(30, TimeUnit.SECONDS)     // Tiempo máximo escribiendo datos al servidor
            .build()

        // Construyo la instancia de Retrofit usando la configuración de arriba
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)               // URL base de toda la API de Medisoft
            .client(client)                            // Cliente HTTP ya configurado
            .addConverterFactory(GsonConverterFactory.create())  // Gson → convierte JSON en objetos Kotlin
            .build()
            .create(ApiService::class.java)            // Genero la implementación de ApiService
    }
}