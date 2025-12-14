package com.example.medisoftmobile.repository

import com.example.medisoftmobile.model.ApiResponse
import com.example.medisoftmobile.model.LoginResponse
import com.example.medisoftmobile.network.ApiService
import com.example.medisoftmobile.utils.SessionManager
import com.google.gson.Gson
import org.json.JSONObject

/**
 * AuthRepository
 *
 * En este repositorio centralizo toda la lógica de autenticación de Medisoft
 * (login y registro) y el manejo de la sesión del usuario.
 *
 * La idea es que las Activities / ViewModels no hablen directamente con Retrofit,
 * sino que usen este repositorio, que ya se encarga de:
 *
 *  - Armar el body para el backend
 *  - Llamar a los endpoints de ApiService
 *  - Procesar la respuesta (ok / error)
 *  - Guardar los datos del usuario en SessionManager
 *  - Devolver un Result<T> para que la capa de UI pueda reaccionar fácilmente
 */
class AuthRepository(
    private val apiService: ApiService
) {

    /**
     * Login del usuario (cliente/afiliado).
     *
     * Recibe el email o DNI y la contraseña que el usuario ingresó en el formulario
     * y llama al endpoint login.php a través de ApiService.
     *
     * Devuelvo un Result<LoginResponse>:
     *   - Result.success(loginData) si todo salió bien
     *   - Result.failure(Exception) con el mensaje de error si algo falló
     */
    suspend fun login(
        emailOrDni: String,
        password: String
    ): Result<LoginResponse> {
        return try {
            // Armo el body que espera mi backend PHP
            val body = mapOf(
                "usuario" to emailOrDni,
                "password" to password
            )

            // Llamo al endpoint de login usando Retrofit
            val response = apiService.login(body)

            //  MANEJO CORRECTO DE ERRORES HTTP (códigos 4xx / 5xx)
            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string()

                return if (errorBody != null) {
                    try {
                        // Intento parsear el cuerpo de error como JSON
                        val jsonError = JSONObject(errorBody)
                        val mensaje = jsonError.optString("message", "Error al iniciar sesión")
                        Result.failure(Exception(mensaje))
                    } catch (e: Exception) {
                        // Si el backend no devuelve un JSON válido, muestro un mensaje genérico con el código HTTP
                        Result.failure(Exception("Error de conexión (${response.code()})"))
                    }
                } else {
                    // Si no hay body de error, también devuelvo un mensaje genérico
                    Result.failure(Exception("Error de conexión (${response.code()})"))
                }
            }

            // RESPUESTA EXITOSA (código 200–299)
            val apiResponse: ApiResponse<LoginResponse>? = response.body()

            // Si por algún motivo el body vino nulo, lo considero un error
            if (apiResponse == null) {
                return Result.failure(Exception("Respuesta vacía del servidor"))
            }

            // Si el backend me indica ok = false, también lo trato como error de negocio
            if (apiResponse.ok != true) {
                val msg = apiResponse.message ?: "Error al iniciar sesión"
                return Result.failure(Exception(msg))
            }

            // Extraigo los datos de login (token + datos del usuario)
            val loginData = apiResponse.data
            if (loginData == null) {
                return Result.failure(Exception("No se recibieron datos del usuario"))
            }

            // GUARDAR TODOS LOS DATOS DEL USUARIO EN LA SESIÓN
            // De esta forma el resto de la app puede acceder al token y a la info básica del usuario.
            SessionManager.saveToken(loginData.token)
            SessionManager.saveUserId(loginData.usuario.id)
            SessionManager.saveUserName(loginData.usuario.nombre)
            SessionManager.saveUserEmail(loginData.usuario.email)
            SessionManager.saveUserRol(loginData.usuario.rol)

            // Devuelvo éxito con el objeto LoginResponse completo
            Result.success(loginData)
        } catch (e: Exception) {
            // Cualquier excepción (problemas de red, parsing, etc.) se encapsula en un Result.failure
            Result.failure(e)
        }
    }

    /**
     * Registro de un nuevo cliente/afiliado desde la app.
     *
     * Armo el mapa con los datos del formulario y llamo a register_cliente.php
     * mediante ApiService. Si el backend responde correctamente, devuelvo
     * un mensaje de éxito; si no, devuelvo un Result.failure con el mensaje
     * de error correspondiente.
     */
    suspend fun register(
        nombre: String,
        email: String,
        dniOCuit: String,
        telefono: String?,
        password: String,
        passwordConfirmation: String
    ): Result<String> {
        return try {
            // Armo el body con los campos obligatorios
            val body = mutableMapOf<String, String>(
                "nombre" to nombre,
                "dni" to dniOCuit,
                "email" to email,
                "password" to password,
                "password_confirmation" to passwordConfirmation
            )

            // Si el usuario cargó un teléfono, lo agrego (campo opcional)
            if (!telefono.isNullOrEmpty()) {
                body["telefono"] = telefono
            }

            // Llamada al endpoint de registro
            val response = apiService.register(body)

            //  MANEJO CORRECTO DE ERRORES HTTP
            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string()

                return if (errorBody != null) {
                    try {
                        // Intento leer el mensaje del backend
                        val jsonError = JSONObject(errorBody)
                        val mensaje = jsonError.optString("message", "No se pudo completar el registro")
                        Result.failure(Exception(mensaje))
                    } catch (e: Exception) {
                        // Si el error no viene en JSON, muestro un mensaje genérico con el código
                        Result.failure(Exception("Error de conexión (${response.code()})"))
                    }
                } else {
                    Result.failure(Exception("Error de conexión (${response.code()})"))
                }
            }

            // Si la respuesta HTTP fue exitosa, intento parsear el ApiResponse
            val apiResponse: ApiResponse<Any>? = response.body()

            if (apiResponse == null) {
                return Result.failure(Exception("Respuesta vacía del servidor"))
            }

            // Si el backend no trae mensaje, uso uno por defecto
            val successMessage = apiResponse.message
                ?: "Registro exitoso. Ya podés iniciar sesión."

            // Devuelvo solo el mensaje para mostrar en la UI
            Result.success(successMessage)
        } catch (e: Exception) {
            // Cualquier excepción la paso como fallo
            Result.failure(e)
        }
    }

    /**
     * Método de conveniencia para saber si el usuario ya tiene sesión iniciada.
     *
     * Simplemente delego en SessionManager, que es quien sabe si hay
     * token y datos de usuario almacenados localmente.
     */
    fun isLoggedIn(): Boolean {
        return SessionManager.isLoggedIn()
    }
}