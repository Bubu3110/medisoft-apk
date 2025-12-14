package com.example.medisoftmobile.model

/**
 * Representa el contenido del campo "data" que devuelve login.php.
 *
 * Cuando el usuario se loguea correctamente, el backend me devuelve
 * este objeto dentro de la respuesta. Contiene todo lo que necesito
 * para mantener la sesión activa.
 *
 * Campos:
 *   - token: JWT o token de sesión para autenticar las siguientes requests
 *   - usuario: objeto con los datos del usuario que se logueó
 *
 *
 */
data class LoginResponse(
    val token: String,
    val usuario: UsuarioLogin
)
