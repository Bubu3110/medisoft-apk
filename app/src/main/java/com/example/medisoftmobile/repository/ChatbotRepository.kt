package com.example.medisoftmobile.repository

import android.content.Context
import android.util.Log
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.model.ChatMessage
import com.example.medisoftmobile.model.ChatbotConversacion
import com.example.medisoftmobile.model.toChatMessageList
import org.json.JSONArray
import org.json.JSONObject

/**
 * En este repositorio centralizo toda la comunicación entre la app móvil
 * y el chatbot de Medisoft que tengo del lado del servidor (PHP).
 *
 * Uso la librería Volley para:
 *   - Enviar mensajes del usuario al backend
 *   - Consultar el historial de conversaciones guardado en la base de datos
 *
 * A partir de las respuestas JSON que me devuelve el servidor:
 *   - Las transformo en modelos Kotlin (ChatbotConversacion / ChatMessage)
 *   - Expongo callbacks hacia la capa de UI para actualizar la pantalla del chat
 *
 * De esta forma, la Activity/Fragment del chatbot no necesita conocer detalles
 * sobre HTTP, URLs ni parsing de JSON: solo llama a este repositorio.
 */
class ChatbotRepository(private val context: Context) {

    // Cola de requests de Volley que se reutiliza para todas las llamadas del chatbot
    private val queue = Volley.newRequestQueue(context)

    // Endpoints específicos del chatbot en mi servidor
    private val urlHistorial = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/chatbot_historial.php"
    private val urlEnviar = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/chatbot_enviar.php"

    companion object {
        private const val TAG = "ChatbotRepository"   // Tag para logs de depuración
    }

    /**
     * Carga el historial de mensajes del chatbot para un usuario determinado.
     *
     * Flujo:
     *  1. Envío un POST a chatbot_historial.php con el usuario_id.
     *  2. El backend responde con un JSON que incluye status y un array "data".
     *  3. Recorro ese array y lo convierto en una lista de ChatbotConversacion.
     *  4. Finalmente la transformo a List<ChatMessage> con la extensión toChatMessageList()
     *     para adaptarlo al modelo que usa la UI del chat.
     *
     * @param usuarioId ID del usuario logueado, para traer solo su historial.
     * @param callback Se ejecuta en caso de éxito y recibe la lista de mensajes.
     * @param errorCallback Se ejecuta en caso de error con un mensaje legible.
     */
    fun cargarHistorial(
        usuarioId: Int,
        callback: (List<ChatMessage>) -> Unit,
        errorCallback: (String) -> Unit
    ) {
        Log.d(TAG, "Cargando historial para usuario: $usuarioId")

        val request = object : StringRequest(
            Request.Method.POST,
            urlHistorial,
            { response ->
                Log.d(TAG, "Respuesta historial: $response")
                try {
                    val json = JSONObject(response)

                    // Verifico que el backend haya respondido status = "success"
                    if (!json.optString("status", "").equals("success", ignoreCase = true)) {
                        errorCallback("Respuesta inválida del servidor")
                    } else {
                        // Obtengo el array "data" que contiene cada interacción del chatbot
                        val array: JSONArray = json.getJSONArray("data")
                        val listaDB = mutableListOf<ChatbotConversacion>()

                        // Recorro el array y mapeo cada objeto JSON a mi modelo ChatbotConversacion
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            listaDB.add(
                                ChatbotConversacion(
                                    id = obj.getInt("id"),
                                    usuarioId = obj.getInt("usuario_id"),
                                    mensajeUsuario = obj.getString("mensaje_usuario"),
                                    respuestaBot = if (obj.isNull("respuesta_bot")) null else obj.getString("respuesta_bot"),
                                    fechaEnvio = obj.getString("fecha_envio"),
                                    leido = obj.getInt("leido"),
                                    canal = obj.getString("canal"),
                                    mensajeIdExterno = if (obj.isNull("mensaje_id_externo")) null else obj.getString("mensaje_id_externo"),
                                    error = obj.getInt("error")
                                )
                            )
                        }

                        // Convierto la lista de registros de base de datos al modelo que usa la UI del chat
                        callback(listaDB.toChatMessageList())
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing historial: ${e.message}")
                    errorCallback("Error al procesar JSON: ${e.message}")
                }
            },
            { error ->
                Log.e(TAG, "Error de red historial: ${error.message}")
                errorCallback("Error de conexión")
            }
        ) {
            // Parámetros POST que envío al backend (form-urlencoded)
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("usuario_id" to usuarioId.toString())
            }

            // Header que indica el tipo de contenido que estoy enviando
            override fun getHeaders(): MutableMap<String, String> {
                return hashMapOf("Content-Type" to "application/x-www-form-urlencoded")
            }
        }

        // Agrego la request a la cola de Volley para que se ejecute
        queue.add(request)
    }

    /**
     * Envía un mensaje del usuario al chatbot y procesa la respuesta del bot.
     *
     * Flujo:
     *  1. Envío un POST a chatbot_enviar.php con:
     *       - usuario_id
     *       - mensaje_usuario (texto que escribió el afiliado)
     *       - canal = "app" (para identificar que viene desde la app móvil)
     *  2. El backend procesa el mensaje (lógica del bot) y devuelve un JSON con:
     *       - status
     *       - data → incluye la respuesta del bot, la fecha, flags, etc.
     *  3. Armo un ChatMessage representando la respuesta del bot y lo devuelvo por callback.
     *
     * @param usuarioId ID del usuario logueado.
     * @param texto Mensaje de texto que el usuario envía al chatbot.
     * @param callback Se ejecuta con el mensaje del bot ya convertido a ChatMessage.
     * @param errorCallback Se ejecuta si ocurre algún error de red o de parseo.
     */
    fun enviarMensaje(
        usuarioId: Int,
        texto: String,
        callback: (ChatMessage?) -> Unit,
        errorCallback: (String) -> Unit
    ) {
        Log.d(TAG, "Enviando mensaje - Usuario: $usuarioId, Texto: $texto")

        val request = object : StringRequest(
            Request.Method.POST,
            urlEnviar,
            { response ->
                Log.d(TAG, "Respuesta enviar: $response")
                try {
                    val json = JSONObject(response)

                    // Verifico que la respuesta del backend sea exitosa
                    if (!json.optString("status", "").equals("success", ignoreCase = true)) {
                        val errorMsg = json.optString("message", "Error desconocido")
                        Log.e(TAG, "Error del servidor: $errorMsg")
                        errorCallback(errorMsg)
                    } else {
                        // Extraigo el objeto "data" que contiene la información del mensaje del bot
                        val data = json.getJSONObject("data")
                        val respuesta = if (data.isNull("respuesta_bot")) "" else data.getString("respuesta_bot")
                        val fecha = data.optString("fecha_envio", null)
                        val mostrarMenu = data.optBoolean("mostrar_menu", false)

                        Log.d(TAG, "Respuesta bot: $respuesta, mostrarMenu: $mostrarMenu")

                        // Construyo el mensaje del bot en formato ChatMessage
                        val botMsg = ChatMessage(
                            id = data.optInt("id"),
                            usuarioId = usuarioId,
                            text = respuesta,
                            isUser = false,          // false porque este mensaje es del bot
                            fechaEnvio = fecha,
                            mostrarMenu = mostrarMenu
                        )

                        callback(botMsg)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing enviar: ${e.message}")
                    errorCallback("Error al procesar JSON: ${e.message}")
                }
            },
            { error ->
                Log.e(TAG, "Error de red enviar: ${error.message}")
                errorCallback("Error de conexión: ${error.message}")
            }
        ) {
            // Parámetros POST que envío al endpoint de envío de mensajes
            override fun getParams(): MutableMap<String, String> {
                Log.d(TAG, "Params: usuario_id=$usuarioId, mensaje_usuario=$texto")
                return hashMapOf(
                    "usuario_id" to usuarioId.toString(),
                    "mensaje_usuario" to texto,
                    "canal" to "app"       // Identifico el origen del mensaje
                )
            }

            override fun getHeaders(): MutableMap<String, String> {
                return hashMapOf("Content-Type" to "application/x-www-form-urlencoded")
            }
        }

        // Encolo la request para que Volley la ejecute
        queue.add(request)
    }
}