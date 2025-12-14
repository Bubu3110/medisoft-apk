package com.example.medisoftmobile.ui

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medisoftmobile.databinding.ActivityChatbotBinding
import com.example.medisoftmobile.model.ChatMessage
import com.example.medisoftmobile.repository.ChatbotRepository
import com.example.medisoftmobile.ui.adapter.ChatMessageAdapter
import com.example.medisoftmobile.utils.SessionManager

/**
 * ChatbotActivity - Pantalla del asistente virtual de Medisoft.
 *
 * Esta Activity implementa la interfaz de chat donde el usuario puede:
 *  - Enviar consultas al chatbot.
 *  - Seleccionar opciones rápidas de un menú dinámico.
 *  - Ver el historial de interacción con el bot.
 *
 * La comunicación con el backend se maneja a través de ChatbotRepository,
 * mientras que la UI se actualiza con ChatMessageAdapter.
 */
class ChatbotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatbotBinding
    private lateinit var adapter: ChatMessageAdapter
    private lateinit var repo: ChatbotRepository

    private var usuarioId: Int = -1

    companion object {
        private const val TAG = "ChatbotActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Repositorio que maneja la lógica de red (Volley)
        repo = ChatbotRepository(this)

        // -----------------------------
        // Configuración de la Toolbar
        // -----------------------------
        setSupportActionBar(binding.toolbarChatbot)
        binding.toolbarChatbot.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // -----------------------------
        // Obtener el ID del usuario desde SessionManager
        // -----------------------------
        usuarioId = SessionManager.getUserId().toInt()
        Log.d(TAG, "Usuario ID obtenido: $usuarioId")

        if (usuarioId <= 0) {
            Log.e(TAG, "Usuario ID inválido: $usuarioId")
            Toast.makeText(this, "No se pudo identificar al usuario.", Toast.LENGTH_SHORT).show()
        }

        // ----------------------------------------
        // Inicializar adapter con callback de menú
        // ----------------------------------------
        adapter = ChatMessageAdapter(mutableListOf()) { opcion ->
            // Cuando el usuario toca una opción del menú funcional, envío el mensaje automáticamente
            enviarMensajeDesdeOpcion(opcion)
        }

        binding.rvMensajes.layoutManager = LinearLayoutManager(this)
        binding.rvMensajes.adapter = adapter

        // Mostrar mensaje inicial del asistente virtual
        mostrarBienvenida()

        // ----------------------------------------
        // Evento del botón enviar
        // ----------------------------------------
        binding.btnEnviar.setOnClickListener {
            val msg = binding.etMensaje.text.toString().trim()
            if (msg.isEmpty()) return@setOnClickListener

            // Agrego el mensaje a la UI
            agregarMensajeUsuario(msg)

            // Limpio input
            binding.etMensaje.setText("")

            // Envío al backend
            enviarMensaje(msg)
        }
    }

    /**
     * Muestra el mensaje introductorio del asistente virtual,
     * con el menú inicial habilitado.
     *
     * Este mensaje no viene del backend, sino que se genera localmente
     * para dar una sensación inmediata de interacción.
     */
    private fun mostrarBienvenida() {
        val bienvenida = ChatMessage(
            id = null,
            usuarioId = usuarioId,
            text = "¡Hola! Soy el asistente virtual de Medisoft.\n\n¿En qué puedo ayudarte hoy?",
            isUser = false,
            fechaEnvio = null,
            mostrarMenu = true
        )
        adapter.addMessage(bienvenida)
    }

    /**
     * Agrega un mensaje del usuario a la interfaz.
     * Esto actualiza el RecyclerView antes de enviar el mensaje al servidor.
     */
    private fun agregarMensajeUsuario(texto: String) {
        val userMsg = ChatMessage(
            id = null,
            usuarioId = usuarioId,
            text = texto,
            isUser = true,
            fechaEnvio = null,
            mostrarMenu = false
        )
        adapter.addMessage(userMsg)

        // Desplazo la lista hacia el último mensaje
        binding.rvMensajes.scrollToPosition(adapter.itemCount - 1)
    }

    /**
     * Envía un mensaje cuando el usuario toca una opción del menú dinámico.
     * Las opciones vienen como "1", "2", "3"... y acá las traduzco
     * para que el usuario vea un texto más natural.
     */
    private fun enviarMensajeDesdeOpcion(opcion: String) {

        // Traducción visual para mostrar el texto del menú
        val textoOpcion = when (opcion) {
            "1" -> "Facturas"
            "2" -> "Pagos"
            "3" -> "Incidentes"
            "4" -> "Hablar con soporte"
            else -> opcion
        }

        agregarMensajeUsuario(textoOpcion)

        // Envío la opción en su formato original al backend
        enviarMensaje(opcion)
    }

    /**
     * Envío genérico de mensaje al chatbot.
     *
     * Llama al repositorio, que hace la request POST usando Volley.
     * Si llega una respuesta válida, la agrego al RecyclerView.
     * Si hay un error, muestro un mensaje fallback local.
     */
    private fun enviarMensaje(texto: String) {
        if (usuarioId <= 0) {
            Toast.makeText(this, "Error: usuario no identificado", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "Enviando mensaje: '$texto' para usuario: $usuarioId")

        repo.enviarMensaje(
            usuarioId,
            texto,
            callback = { botMsg ->
                if (botMsg != null) {
                    Log.d(TAG, "Respuesta del bot: ${botMsg.text}")
                    adapter.addMessage(botMsg)
                    binding.rvMensajes.scrollToPosition(adapter.itemCount - 1)
                }
            },
            errorCallback = { error ->
                Log.e(TAG, "Error: $error")

                // Mensaje fallback local si el servidor no responde
                val errorMsg = ChatMessage(
                    id = null,
                    usuarioId = usuarioId,
                    text = "Lo siento, hubo un problema de conexión. ¿Podés intentar de nuevo?",
                    isUser = false,
                    fechaEnvio = null,
                    mostrarMenu = true
                )
                adapter.addMessage(errorMsg)
                binding.rvMensajes.scrollToPosition(adapter.itemCount - 1)
            }
        )
    }
}
