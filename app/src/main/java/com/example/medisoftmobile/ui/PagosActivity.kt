package com.example.medisoftmobile.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.databinding.ActivityPagosBinding
import com.example.medisoftmobile.utils.SessionManager
import org.json.JSONObject

/**
 * Pantalla para pagar una factura con MercadoPago o transferencia.
 *
 * En esta Activity el usuario puede:
 *   1. Pagar con MercadoPago (tarjeta, débito, dinero en cuenta)
 *   2. Pagar por transferencia manual (alias + comprobante)
 *
 * El flujo de MercadoPago:
 *   - Llamo al backend para crear una "preferencia" de pago
 *   - El backend devuelve un link (init_point)
 *   - Abro ese link en el navegador
 *   - El usuario completa el pago en MercadoPago
 *   - MercadoPago notifica al webhook y actualiza la factura
 *
 *
 */
class PagosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPagosBinding

    // URL base de la API
    private val API_BASE_URL = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/"

    // Tag para logs
    companion object {
        private const val TAG = "PagosActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPagosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Oculto ActionBar para mantener diseño Medisoft
        supportActionBar?.hide()

        // Configuro botones y listeners principales de la pantalla
        configurarBotonVolver()
        configurarBotonMercadoPago()
        configurarUI()
    }

    /**
     * Configuro los textos de la pantalla con los datos de la factura.
     */
    private fun configurarUI() {
        // Muestro el alias para transferencias
        binding.tvPagosDescripcion.text = "Alias para transferencias: micaeladanielab.mp"
    }

    /**
     * Botón para volver al Home (MainActivity).
     *
     * Uso CLEAR_TOP + NEW_TASK para limpiar la pila de Activities y evitar
     * que el usuario vuelva accidentalmente al flujo de pagos.
     */
    private fun configurarBotonVolver() {
        binding.btnVolverInicioPagos.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            finish()
        }
    }

    /**
     * Botón principal "Pagar con MercadoPago".
     *
     * Cuando el usuario toca el botón, creo la preferencia y abro MP.
     */
    private fun configurarBotonMercadoPago() {
        binding.btnMarcarPago.setOnClickListener {
            pagarConMercadoPago()
        }
    }

    /**
     * Crea una preferencia de pago en MercadoPago y abre el checkout.
     *
     * Llamo al endpoint mercadopago_crear_preferencia.php que:
     *   - Recibe: factura_id, cliente_id, monto
     *   - Devuelve: init_point (URL del checkout de MercadoPago)
     *
     * Después abro ese link en el navegador para que el usuario pague.
     */
    private fun pagarConMercadoPago() {
        Log.d(TAG, "=== INICIANDO PAGO CON MERCADOPAGO ===")

        // Obtengo los datos que necesito
        val usuarioId = obtenerUsuarioIdActual()
        val facturaId = intent.getIntExtra("factura_id", -1)
        val monto = intent.getDoubleExtra("monto", 0.0)

        Log.d(TAG, "Usuario: $usuarioId, Factura: $facturaId, Monto: $monto")

        // Valido que los datos estén bien
        if (usuarioId == -1 || facturaId == -1 || monto <= 0.0) {
            Toast.makeText(this, "Datos inválidos del pago", Toast.LENGTH_SHORT).show()
            return
        }

        // Deshabilito el botón mientras proceso
        binding.btnMarcarPago.isEnabled = false
        binding.btnMarcarPago.text = "Procesando..."

        // URL del endpoint que crea la preferencia
        val url = "${API_BASE_URL}mercadopago_crear_preferencia.php"

        // Armo el JSON con los datos del pago
        val jsonBody = JSONObject().apply {
            put("factura_id", facturaId)
            put("cliente_id", usuarioId)
            put("monto", monto)
            put("numero_factura", facturaId.toString())
            put("descripcion", "Factura #$facturaId - Medisoft")
        }

        Log.d(TAG, "Enviando a MP: $jsonBody")

        // Creo el request JSON
        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            jsonBody,
            { response ->
                // Callback exitoso
                Log.d(TAG, "Respuesta MP: $response")

                val ok = response.optBoolean("ok", false)

                if (ok) {
                    // Obtengo el link de pago
                    val initPoint = response.optString("init_point", "")

                    if (initPoint.isNotEmpty()) {
                        // Abro MercadoPago en el navegador
                        abrirMercadoPago(initPoint)
                    } else {
                        mostrarError("No se obtuvo el link de pago")
                    }
                } else {
                    val mensaje = response.optString("message", "Error al crear preferencia")
                    mostrarError(mensaje)
                }

                // Restauro el botón
                restaurarBoton()
            },
            { error ->
                // Callback de error
                Log.e(TAG, "Error Volley: ${error.message}")
                mostrarError("Error de conexión")
                restaurarBoton()
            }
        )

        // Ejecuto el request
        Volley.newRequestQueue(this).add(request)
    }

    /**
     * Abre el checkout de MercadoPago en el navegador.
     *
     * El usuario completa el pago ahí y MercadoPago lo redirige
     * a las URLs de success/failure/pending que configuramos en el backend.
     */
    private fun abrirMercadoPago(url: String) {
        Log.d(TAG, "Abriendo MercadoPago: $url")

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)

            Toast.makeText(
                this,
                "Completá el pago en MercadoPago",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            Log.e(TAG, "Error abriendo navegador: ${e.message}")
            mostrarError("No se pudo abrir MercadoPago")
        }
    }

    /**
     * Restaura el botón a su estado original.
     */
    private fun restaurarBoton() {
        binding.btnMarcarPago.isEnabled = true
        binding.btnMarcarPago.text = "💳 Pagar con MercadoPago"
    }

    /**
     * Muestra un mensaje de error.
     */
    private fun mostrarError(mensaje: String) {
        Log.e(TAG, "Error: $mensaje")
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    /**
     * Obtengo el id del usuario almacenado en SessionManager.
     *
     * El sistema trabaja internamente con Long, así que lo convierto a Int.
     */
    private fun obtenerUsuarioIdActual(): Int {
        return SessionManager.getUserId().toInt()
    }
}