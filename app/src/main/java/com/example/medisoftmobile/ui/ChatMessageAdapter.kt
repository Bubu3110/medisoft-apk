package com.example.medisoftmobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medisoftmobile.databinding.ItemMessageBotBinding
import com.example.medisoftmobile.databinding.ItemMessageOptionsBinding
import com.example.medisoftmobile.databinding.ItemMessageUserBinding
import com.example.medisoftmobile.model.ChatMessage

/**
 * Adaptador para el chat del Chatbot de Medisoft.
 *
 * Maneja 3 tipos de mensajes en la conversación:
 *   - Usuario: mensaje del usuario (alineado a la derecha)
 *   - Bot simple: respuesta del bot con texto
 *   - Bot con opciones: respuesta del bot con botones clickeables
 *
 * Cada tipo de mensaje usa un layout diferente para mostrar
 * el contenido de forma apropiada.
 *
 * Autor: Micaela Bugueyro
 */
class ChatMessageAdapter(
    private val messages: MutableList<ChatMessage>,
    private val onOptionClick: ((String) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        // Constantes para identificar el tipo de mensaje
        private const val TYPE_USER = 1        // Mensaje del usuario
        private const val TYPE_BOT = 2         // Mensaje simple del bot
        private const val TYPE_BOT_OPTIONS = 3 // Mensaje del bot con opciones
    }

    /**
     * Determino qué tipo de vista usar según el mensaje.
     *
     * Si es del usuario → TYPE_USER
     * Si es del bot con menú → TYPE_BOT_OPTIONS
     * Si es del bot sin menú → TYPE_BOT
     */
    override fun getItemViewType(position: Int): Int {
        val msg = messages[position]
        return when {
            msg.isUser -> TYPE_USER
            msg.mostrarMenu -> TYPE_BOT_OPTIONS
            else -> TYPE_BOT
        }
    }

    /**
     * Creo el ViewHolder correspondiente según el tipo de mensaje.
     * Cada tipo infla un layout diferente.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_USER -> {
                val binding = ItemMessageUserBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                UserMessageViewHolder(binding)
            }
            TYPE_BOT_OPTIONS -> {
                val binding = ItemMessageOptionsBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                BotOptionsViewHolder(binding)
            }
            else -> {
                val binding = ItemMessageBotBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                BotMessageViewHolder(binding)
            }
        }
    }

    /**
     * Enlazo los datos del mensaje con el ViewHolder correspondiente.
     */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]

        when (holder) {
            is UserMessageViewHolder -> holder.bind(msg)
            is BotMessageViewHolder -> holder.bind(msg)
            is BotOptionsViewHolder -> holder.bind(msg)
        }
    }

    override fun getItemCount(): Int = messages.size

    /**
     * Agrego un mensaje nuevo al final de la lista.
     * Lo uso cuando el usuario envía un mensaje o el bot responde.
     */
    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    /**
     * Reemplazo toda la lista de mensajes.
     * Lo uso para cargar el historial del chat.
     */
    fun setMessages(list: List<ChatMessage>) {
        messages.clear()
        messages.addAll(list)
        notifyDataSetChanged()
    }

    // =========================================================================
    // VIEW HOLDERS
    // =========================================================================

    /**
     * ViewHolder para mensajes del usuario.
     */
    inner class UserMessageViewHolder(
        private val binding: ItemMessageUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(msg: ChatMessage) {
            binding.tvMensajeUser.text = msg.text
        }
    }

    /**
     * ViewHolder para mensajes simples del bot.
     */
    inner class BotMessageViewHolder(
        private val binding: ItemMessageBotBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(msg: ChatMessage) {
            binding.tvMensajeBot.text = msg.text
        }
    }

    /**
     * ViewHolder para mensajes del bot con opciones/botones.
     * Cuando el usuario toca una opción, llamo al callback onOptionClick.
     */
    inner class BotOptionsViewHolder(
        private val binding: ItemMessageOptionsBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(msg: ChatMessage) {
            binding.tvMensajeBot.text = msg.text

            // Configuro clicks en las opciones del menú
            binding.btnOpcion1.setOnClickListener {
                onOptionClick?.invoke("1")
            }
            binding.btnOpcion2.setOnClickListener {
                onOptionClick?.invoke("2")
            }
            binding.btnOpcion3.setOnClickListener {
                onOptionClick?.invoke("3")
            }
            binding.btnOpcion4.setOnClickListener {
                onOptionClick?.invoke("4")
            }
        }
    }
}