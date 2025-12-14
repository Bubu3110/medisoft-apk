/**
 * SessionManager - Gestión de sesión de CLIENTES en la app Medisoft.
 *
 * Aclaro algo importante: cuando en la app digo "usuario",
 * en realidad me refiero al CLIENTE (empresa/afiliado).
 * Los empleados internos de Medisoft pertenecen a otra tabla
 * y no usan esta aplicación.
 *
 * Por eso acá manejo exclusivamente la sesión del CLIENTE:
 * - getUserId() devuelve el ID real del cliente
 * - getUserName() devuelve el nombre/razón social
 * Toda la información que guardo acá se usa en Home, Perfil, etc.
 */
package com.example.medisoftmobile.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Esta clase centraliza todo lo relacionado con la sesión:
 * token, datos del cliente, email, CUIT, teléfono, rol, etc.
 * Uso SharedPreferences para que la sesión persista aunque se cierre la app.
 */
object SessionManager {

    // Nombre del archivo donde guardo toda la información de sesión.
    private const val PREF_NAME = "medisoft_prefs"

    // Claves internas para cada dato que necesito almacenar.
    private const val KEY_TOKEN = "auth_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_CUIT = "user_cuit"
    private const val KEY_USER_TELEFONO = "user_telefono"
    private const val KEY_USER_ROL = "user_rol"

    // SharedPreferences es donde se guardan todos los valores.
    private lateinit var prefs: SharedPreferences

    /**
     * Inicializo SharedPreferences una sola vez,
     * normalmente en MedisoftApplication.
     */
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // ------------------------------------------------------------
    // TOKEN
    // ------------------------------------------------------------

    /** Guardo el token que me devuelve la API al iniciar sesión. */
    fun saveToken(token: String?) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    /** Recupero el token actual. Si no existe, devuelve null. */
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    // ------------------------------------------------------------
    // USER ID
    // ------------------------------------------------------------

    /** Guardo el ID del cliente que inició sesión. */
    fun saveUserId(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
    }

    /** Devuelvo el ID del cliente; si no hay sesión, vuelve 0. */
    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, 0L)
    }

    // ------------------------------------------------------------
    // USER NAME
    // ------------------------------------------------------------

    /** Guardo el nombre/razón social del cliente. */
    fun saveUserName(name: String?) {
        prefs.edit().putString(KEY_USER_NAME, name).apply()
    }

    /** Devuelvo el nombre del cliente para mostrarlo en la app. */
    fun getUserName(): String {
        return prefs.getString(KEY_USER_NAME, "") ?: ""
    }

    // ------------------------------------------------------------
    // USER EMAIL
    // ------------------------------------------------------------

    /** Guardo el email del cliente. */
    fun saveUserEmail(email: String?) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply()
    }

    /** Devuelvo el email. */
    fun getUserEmail(): String {
        return prefs.getString(KEY_USER_EMAIL, "") ?: ""
    }

    // ------------------------------------------------------------
    // USER CUIT
    // ------------------------------------------------------------

    /** Guardo el CUIT/CUIL del cliente. */
    fun saveUserCuit(cuit: String?) {
        prefs.edit().putString(KEY_USER_CUIT, cuit).apply()
    }

    /** Devuelvo el CUIT guardado. */
    fun getUserCuit(): String {
        return prefs.getString(KEY_USER_CUIT, "") ?: ""
    }

    // ------------------------------------------------------------
    // USER TELEFONO
    // ------------------------------------------------------------

    /** Guardo el teléfono del cliente. */
    fun saveUserTelefono(telefono: String?) {
        prefs.edit().putString(KEY_USER_TELEFONO, telefono).apply()
    }

    /** Devuelvo el teléfono actual; si no está definido, vuelvo string vacío. */
    fun getUserTelefono(): String {
        return prefs.getString(KEY_USER_TELEFONO, "") ?: ""
    }

    /**
     * Actualizo SOLO el teléfono del cliente.
     * Lo uso cuando el cliente edita su perfil.
     */
    fun updateUserTelefono(telefono: String) {
        prefs.edit().putString(KEY_USER_TELEFONO, telefono).apply()
    }

    // ------------------------------------------------------------
    // USER ROL
    // ------------------------------------------------------------

    /** Guardo el rol del cliente. Por defecto es "cliente". */
    fun saveUserRol(rol: String?) {
        prefs.edit().putString(KEY_USER_ROL, rol).apply()
    }

    /** Devuelvo el rol. Si no existe, vuelvo "cliente". */
    fun getUserRol(): String {
        return prefs.getString(KEY_USER_ROL, "cliente") ?: "cliente"
    }

    // ------------------------------------------------------------
    // ESTADO DE SESIÓN
    // ------------------------------------------------------------

    /**
     * Indica si el cliente tiene sesión activa.
     * Para eso verifico:
     * - que exista un token
     * - que el ID sea válido (mayor a 0)
     */
    fun isLoggedIn(): Boolean {
        return getToken() != null && getUserId() > 0
    }

    // ------------------------------------------------------------
    // CERRAR SESIÓN
    // ------------------------------------------------------------

    /** Borro absolutamente toda la sesión guardada. */
    fun clear() {
        prefs.edit().clear().apply()
    }
}
