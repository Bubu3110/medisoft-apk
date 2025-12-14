package com.example.medisoftmobile.model

/**
 * Datos del usuario logueado, tal como los entrega mi API.
 * Los guardo en SessionManager para mantener su sesión.
 */
data class UsuarioLogin(
    val id: Long,
    val nombre: String,
    val email: String,
    val dni: String,
    val telefono: String?,
    val rol: String
)

