package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.R
import com.example.medisoftmobile.utils.SessionManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

/**
 * PerfilActivity
 *
 * Pantalla de perfil del usuario donde puede:
 * - Ver todos sus datos (nombre, email, CUIT, dirección, etc.)
 * - SOLO puede EDITAR el campo de teléfono
 * - Todos los demás campos son de solo lectura (los llena la empresa)
 *
 * Esta pantalla refleja la decisión de diseño de que el afiliado/cliente
 * no pueda modificar datos sensibles (razón social, CUIT, domicilio, etc.),
 * sino únicamente su teléfono de contacto.
 */
class PerfilActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "PerfilActivity"
        // Endpoint del backend que actualiza el teléfono del usuario
        private const val URL_ACTUALIZAR = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/perfil_actualizar.php"
    }

    // Campos de solo lectura (disabled)
    private lateinit var etNombre: AppCompatEditText
    private lateinit var etCuit: AppCompatEditText
    private lateinit var etEmail: AppCompatEditText
    private lateinit var etCalle: AppCompatEditText
    private lateinit var etNumero: AppCompatEditText
    private lateinit var etLocalidad: AppCompatEditText
    private lateinit var etProvincia: AppCompatEditText
    private lateinit var etPais: AppCompatEditText

    // Campo EDITABLE (único dato que el usuario puede cambiar)
    private lateinit var etTelefono: AppCompatEditText

    // Mensaje de error asociado al campo teléfono
    private lateinit var tvErrorTelefono: TextView

    // Botón de guardar cambios
    private lateinit var btnGuardar: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        Log.d(TAG, "onCreate - Iniciando PerfilActivity")

        // Configurar toolbar como barra de acción de la Activity
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.perfil_titulo)

        // Inicializo todas las vistas del layout
        inicializarVistas()

        // Cargo los datos actuales del perfil desde SessionManager
        cargarDatosPerfil()

        // Listener del botón "Guardar"
        btnGuardar.setOnClickListener {
            Log.d(TAG, "Botón Guardar presionado")
            validarYGuardar()
        }

        // Listener de la flecha del toolbar para volver atrás
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    /**
     * En este método obtengo las referencias de todos los EditText,
     * el TextView de error y el botón de guardar desde el layout.
     */
    private fun inicializarVistas() {
        // Campos de solo lectura (completados por la empresa)
        etNombre = findViewById(R.id.etNombre)
        etCuit = findViewById(R.id.etCuit)
        etEmail = findViewById(R.id.etEmail)
        etCalle = findViewById(R.id.etCalle)
        etNumero = findViewById(R.id.etNumero)
        etLocalidad = findViewById(R.id.etLocalidad)
        etProvincia = findViewById(R.id.etProvincia)
        etPais = findViewById(R.id.etPais)

        // Campo editable (teléfono)
        etTelefono = findViewById(R.id.etTelefono)

        // Mensaje de error asociado al teléfono
        tvErrorTelefono = findViewById(R.id.tvErrorTelefono)

        // Botón para enviar la actualización al backend
        btnGuardar = findViewById(R.id.btnGuardar)

        Log.d(TAG, "Vistas inicializadas correctamente")
    }

    /**
     * Carga los datos del perfil desde SessionManager
     * y rellena los campos del formulario.
     *
     * En esta versión solo tengo:
     *  - nombre
     *  - email
     *  - CUIT
     *  - teléfono
     *
     * Los campos de dirección quedan preparados para integrarse más adelante.
     */
    private fun cargarDatosPerfil() {
        Log.d(TAG, "Cargando datos del perfil desde SessionManager")

        // Obtener datos de SessionManager
        val nombre = SessionManager.getUserName()
        val email = SessionManager.getUserEmail()
        val cuit = SessionManager.getUserCuit()
        val telefono = SessionManager.getUserTelefono()

        Log.d(TAG, "Datos obtenidos:")
        Log.d(TAG, "  - Nombre: $nombre")
        Log.d(TAG, "  - Email: $email")
        Log.d(TAG, "  - CUIT: $cuit")
        Log.d(TAG, "  - Teléfono: $telefono")

        // Rellenar campos de solo lectura
        etNombre.setText(nombre)
        etCuit.setText(cuit)
        etEmail.setText(email)

        // Rellenar campo editable (teléfono)
        etTelefono.setText(telefono)

        // TODO: Cuando se agreguen campos de dirección a SessionManager:
        // etCalle.setText(SessionManager.getUserCalle())
        // etNumero.setText(SessionManager.getUserNumero())
        // etLocalidad.setText(SessionManager.getUserLocalidad())
        // etProvincia.setText(SessionManager.getUserProvincia())
        // etPais.setText(SessionManager.getUserPais())
    }

    /**
     * Valida el teléfono y, si es correcto, dispara la actualización en el servidor.
     *
     * Acá separo la lógica en:
     *  - Validación de formato
     *  - Mostrar/ocultar error
     *  - Llamar a la función que hace el POST al backend
     */
    private fun validarYGuardar() {
        val telefono = etTelefono.text.toString().trim()

        Log.d(TAG, "Validando teléfono: $telefono")

        // Validar formato
        if (!esTelefonoValido(telefono)) {
            Log.e(TAG, "Teléfono inválido")
            tvErrorTelefono.visibility = View.VISIBLE
            etTelefono.requestFocus()
            return
        }

        // Si el formato es correcto, oculto el error
        tvErrorTelefono.visibility = View.GONE

        // Guardar en servidor
        actualizarTelefonoEnServidor(telefono)
    }

    /**
     * Valida el formato del teléfono.
     *
     * Regla:
     *  - No puede estar vacío
     *  - Acepto entre 9 y 15 caracteres numéricos (permito el prefijo +)
     *
     * Uso esta lógica flexible para no atarme a un único formato de país.
     */
    private fun esTelefonoValido(telefono: String): Boolean {
        if (telefono.isBlank()) {
            Log.e(TAG, "Teléfono vacío")
            return false
        }

        // Limpio caracteres no numéricos (excepto +)
        val limpio = telefono.replace(Regex("[^0-9+]"), "")

        // Validar longitud: 9-15 dígitos
        val esValido = limpio.length in 9..15

        if (!esValido) {
            Log.e(
                TAG,
                "Teléfono inválido: '$telefono' (limpio: '$limpio', longitud: ${limpio.length})"
            )
        } else {
            Log.d(
                TAG,
                "Teléfono válido: '$telefono' (limpio: '$limpio', longitud: ${limpio.length})"
            )
        }

        return esValido
    }

    /**
     * Envía el teléfono actualizado al servidor vía JSON (POST).
     *
     * Flujo:
     *  1. Valido que el usuario_id sea válido.
     *  2. Construyo el JSON con usuario_id + teléfono.
     *  3. Deshabilito el botón mientras espero respuesta.
     *  4. En caso de éxito:
     *      - actualizo SessionManager
     *      - muestro Toast
     *      - vuelvo al Home (MainActivity)
     *  5. En caso de error:
     *      - muestro mensaje al usuario
     *      - re-habilito el botón
     */
    private fun actualizarTelefonoEnServidor(telefono: String) {
        val usuarioId = SessionManager.getUserId()

        Log.d(TAG, "=== ACTUALIZANDO TELÉFONO ===")
        Log.d(TAG, "Usuario ID: $usuarioId")
        Log.d(TAG, "Teléfono: $telefono")
        Log.d(TAG, "URL: $URL_ACTUALIZAR")

        // Validar que tenemos un usuario válido
        if (usuarioId <= 0) {
            Log.e(TAG, "Usuario ID inválido: $usuarioId")
            Toast.makeText(this, getString(R.string.error_sesion_invalida), Toast.LENGTH_SHORT).show()
            return
        }

        // Crear JSON del request
        val jsonBody = JSONObject().apply {
            put("usuario_id", usuarioId)
            put("telefono", telefono)
        }

        Log.d(TAG, "Request JSON: $jsonBody")

        // Deshabilitar botón mientras se procesa
        btnGuardar.isEnabled = false
        btnGuardar.text = getString(R.string.guardando)

        // Crear request con Volley usando JsonObjectRequest
        val request = JsonObjectRequest(
            Request.Method.POST,
            URL_ACTUALIZAR,
            jsonBody,
            { response ->
                Log.d(TAG, "=== RESPUESTA DEL SERVIDOR ===")
                Log.d(TAG, "Response completo: $response")

                try {
                    val ok = response.optBoolean("ok", false)
                    val message = response.optString("message", "")

                    Log.d(TAG, "OK: $ok")
                    Log.d(TAG, "Message: $message")

                    if (ok) {
                        // Actualizar SessionManager con el nuevo teléfono
                        SessionManager.updateUserTelefono(telefono)
                        Log.d(TAG, "Teléfono actualizado en SessionManager")

                        // Mostrar mensaje de éxito
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                        // Redirigir a MainActivity (Home)
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        // Caso de error del lado del servidor (ok = false)
                        Log.e(TAG, "Error del servidor: $message")
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

                        // Re-habilitar botón
                        btnGuardar.isEnabled = true
                        btnGuardar.text = getString(R.string.perfil_guardar)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parseando respuesta: ${e.message}", e)
                    Toast.makeText(this, getString(R.string.error_procesar_respuesta), Toast.LENGTH_SHORT).show()

                    // Re-habilitar botón
                    btnGuardar.isEnabled = true
                    btnGuardar.text = getString(R.string.perfil_guardar)
                }
            },
            { error ->
                Log.e(TAG, "=== ERROR DE RED ===")
                Log.e(TAG, "Error: ${error.message}", error)

                val errorMsg = when {
                    error.networkResponse != null -> {
                        val statusCode = error.networkResponse.statusCode
                        val data = String(error.networkResponse.data)
                        Log.e(TAG, "Status Code: $statusCode")
                        Log.e(TAG, "Response Data: $data")
                        getString(R.string.error_servidor, statusCode)
                    }
                    else -> getString(R.string.error_conexion)
                }

                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()

                // Re-habilitar botón
                btnGuardar.isEnabled = true
                btnGuardar.text = getString(R.string.perfil_guardar)
            }
        )

        // Agregar request a la cola de Volley para que se ejecute
        Volley.newRequestQueue(this).add(request)
    }
}
