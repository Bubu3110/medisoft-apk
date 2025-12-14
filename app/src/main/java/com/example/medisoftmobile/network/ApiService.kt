package com.example.medisoftmobile.network

import com.example.medisoftmobile.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface donde defino todos los endpoints que consume mi app.
 *
 * Tanto la app móvil como la web comparten los mismos scripts PHP
 * que tengo subidos en Hostinger dentro de:
 *
 *   public_html/medisoft_api/api/medisoft_api/
 *
 * Por eso acá solo declaro las rutas relativas (ej: "login.php")
 * y la BASE_URL la centralizo en Constants.BASE_URL.
 *
 * Esta interface la usa Retrofit para generar automáticamente
 * la implementación de las llamadas HTTP (GET, POST, etc.).
 */
interface ApiService {

    // -----------------------------------------------------------------
    //  AUTENTICACIÓN
    // -----------------------------------------------------------------

    /**
     * Login contra mi backend PHP.
     *
     * Envío un JSON con:
     *   {
     *     "usuario": "<email o DNI>",
     *     "password": "<clave>"
     *   }
     *
     * y el backend responde con un ApiResponse<LoginResponse>
     * donde espero:
     *   - ok      = true / false
     *   - message = mensaje para mostrar
     *   - data    = objeto LoginResponse (token, usuario_id, rol, etc.)
     *
     * @param body Mapa con las credenciales del usuario (usuario + password).
     * @return Response de Retrofit que envuelve un ApiResponse<LoginResponse>,
     *         así puedo manejar tanto la respuesta HTTP como el JSON interno.
     */
    @POST("login.php")
    suspend fun login(
        @Body body: Map<String, String>
    ): Response<ApiResponse<LoginResponse>>

    /**
     * Registro de un nuevo cliente/afiliado.
     *
     * Desde la app móvil armo un JSON con todos los datos del cliente
     * (nombre, email, documento, teléfono, contraseña, etc.) y se lo
     * mando al backend PHP.
     *
     *  La web también usa este mismo endpoint, así que
     *  con esto unifico web + app móvil.
     *
     * El backend responde con:
     *   {
     *     "ok": true/false,
     *     "message": "texto para el usuario",
     *     "data": { ... }  // opcional
     *   }
     *
     * @param body Mapa con los datos del formulario de registro.
     * @return Response con un ApiResponse<Any>, porque en el alta
     *         normalmente solo me interesa si salió bien y el mensaje.
     */
    @POST("register_cliente.php")
    suspend fun register(
        @Body body: Map<String, String>
    ): Response<ApiResponse<Any>>

    // -----------------------------------------------------------------
    //  INCIDENTES
    // -----------------------------------------------------------------

    /**
     * Listado de incidentes del usuario logueado.
     *
     * Le paso el usuario_id como query string y la API me devuelve
     * un ApiResponse<List<Incidente>>.
     *
     * Esto lo uso para mostrar en la app el historial de incidentes
     * que el afiliado ya cargó, con su estado (en proceso, aprobado, etc.).
     *
     * @param usuarioId ID del usuario/cliente que tengo guardado
     *                  en la sesión luego del login.
     * @return Lista de incidentes dentro de un ApiResponse.
     */
    @GET("listar_incidentes.php")
    suspend fun getIncidentes(
        @Query("usuario_id") usuarioId: Int
    ): Response<ApiResponse<List<Incidente>>>

    /**
     * Registro de incidente con adjunto opcional (imagen / PDF).
     *
     * Uso @Multipart porque envío texto + archivo.
     * Cada @Part corresponde a un campo del formulario de incidentes,
     * y el adjunto es un MultipartBody.Part que puede venir nulo si
     * el usuario no adjunta nada.
     *
     * @param usuarioId ID del usuario que reporta el incidente.
     * @param titulo    Título corto del incidente.
     * @param motivo    Motivo principal (categoría).
     * @param tipo      Tipo de incidente (por ejemplo, técnico, facturación, etc.).
     * @param descripcion Descripción detallada del problema.
     * @param adjunto   Archivo opcional (imagen o PDF) que viaja como multipart.
     * @return ApiResponse con el incidente que se registró en el servidor.
     */
    @Multipart
    @POST("registrar_incidente.php")
    suspend fun crearIncidente(
        @Part("usuario_id") usuarioId: RequestBody,
        @Part("titulo") titulo: RequestBody,
        @Part("motivo") motivo: RequestBody,
        @Part("tipo") tipo: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part adjunto: MultipartBody.Part?
    ): Response<ApiResponse<Incidente>>

    // -----------------------------------------------------------------
    //  AYUDA / FAQ
    // -----------------------------------------------------------------

    /**
     * Endpoints de ayuda / FAQ.
     * Devuelve un AyudaResponse con los slides y preguntas frecuentes.
     *
     * Este endpoint lo uso en la pantalla de Soporte/Ayuda para mostrar:
     *  - El carrusel de imágenes (por ejemplo, tips o banners informativos).
     *  - La lista de preguntas frecuentes con sus respuestas.
     */
    @GET("ayuda.php")
    suspend fun getAyuda(): Response<AyudaResponse>

    // -----------------------------------------------------------------
    //  PAGOS
    // -----------------------------------------------------------------

    /**
     * Listado de pagos del usuario.
     *
     * Lo uso para mostrar el historial de pagos en la app.
     * Con el usuario_id filtro solo los pagos de ese cliente,
     * y en la respuesta obtengo una lista de objetos Pago.
     *
     * @param usuarioId ID del usuario para filtrar sus pagos.
     * @return ApiResponse con la lista de pagos del usuario.
     */
    @GET("pagos_listar.php")
    suspend fun getPagos(
        @Query("usuario_id") usuarioId: Int
    ): Response<ApiResponse<List<Pago>>>
}