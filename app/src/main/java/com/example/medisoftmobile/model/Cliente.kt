package com.example.medisoftmobile.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo principal del cliente.
 *
 * La app está pensada para que el usuario final sea siempre un cliente/afiliado,
 * por eso esta clase resume todos sus datos personales.
 * Los campos están anotados con @SerializedName para mapearlos exactamente
 * con la respuesta del backend en Laravel.
 */
data class Cliente(
    @SerializedName("id")           val id: Int,
    @SerializedName("nombre")       val nombre: String,
    @SerializedName("email")        val email: String,
    @SerializedName("dni")          val dni: String,
    @SerializedName("telefono")     val telefono: String? = null,
    @SerializedName("foto_perfil")  val fotoPerfil: String? = null,
    @SerializedName("created_at")   val createdAt: String? = null,
    @SerializedName("updated_at")   val updatedAt: String? = null
)

/**
 * Payload que envío al backend cuando el usuario quiere iniciar sesión.
 *
 * Decidí permitir DNI o Email para que el login sea más simple.
 */
data class LoginRequest(
    @SerializedName("dni_or_email") val dniOrEmail: String,
    @SerializedName("password")     val password: String
)

/**
 * Payload para registrar un nuevo cliente/afiliado desde la app.
 *
 * Mantengo los mismos nombres que usa Laravel para evitar errores
 * y facilitar el parseo con Retrofit.
 */
data class RegisterRequest(
    @SerializedName("nombre")                 val nombre: String,
    @SerializedName("email")                  val email: String,
    @SerializedName("dni")                    val dni: String,
    @SerializedName("telefono")               val telefono: String? = null,
    @SerializedName("password")               val password: String,
    @SerializedName("password_confirmation")  val passwordConfirmation: String
)

/**
 * Respuesta de autenticación que recibo del backend al hacer login.
 *
 * Acá guardo:
 * - Los datos del cliente
 * - El token JWT para autenticar las siguientes llamadas
 * - El tipo de token
 * - El tiempo de expiración
 *
 * Con esto completo la sesión en el SessionManager.
 */
data class AuthResponse(
    @SerializedName("user")          val cliente: Cliente,
    @SerializedName("access_token")  val accessToken: String,
    @SerializedName("token_type")    val tokenType: String = "Bearer",
    @SerializedName("expires_in")    val expiresIn: Int
)

/**
 * Request para pedir recuperación de contraseña enviando sólo el email.
 */
data class ForgotPasswordRequest(
    @SerializedName("email") val email: String
)

/**
 * Request que envío cuando el usuario quiere resetear su contraseña.
 *
 * Incluye el token del correo, el email y las dos contraseñas para validar.
 */
data class ResetPasswordRequest(
    @SerializedName("token")                 val token: String,
    @SerializedName("email")                 val email: String,
    @SerializedName("password")              val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)
