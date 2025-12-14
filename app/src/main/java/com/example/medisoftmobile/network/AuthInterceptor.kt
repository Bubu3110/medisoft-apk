package com.example.medisoftmobile.network

import com.example.medisoftmobile.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor que agrega encabezados comunes a todas las requests HTTP.
 *
 * Este componente lo uso para centralizar los headers que necesito enviar
 * en todas las llamadas que hace Retrofit hacia mi backend PHP.
 *
 * De esta forma NO tengo que repetir el header "Authorization" ni el
 * "Accept: application/json" en cada endpoint de ApiService.
 *
 * Los dos encabezados principales que agrego son:
 *
 * - Accept: application/json               → Le indico al servidor que espero recibir JSON.
 * - Authorization: Bearer <token guardado> → Si el usuario inició sesión, envío su token.
 *
 * OkHttp intercepta cada request antes de salir y permite modificarla,
 * por eso implemento la interfaz Interceptor.
 */
object AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        // Clono la request original para poder agregarle encabezados
        val requestBuilder = chain.request()
            .newBuilder()
            .addHeader("Accept", "application/json")   // Todas mis respuestas deben ser JSON

        // Si tengo un token guardado en SessionManager (después del login),
        // lo agrego automáticamente en el header "Authorization"
        SessionManager.getToken()?.let { token ->
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        // Finalizo la construcción de la request modificada
        // y dejo que continúe el flujo normal de OkHttp
        return chain.proceed(requestBuilder.build())
    }
}