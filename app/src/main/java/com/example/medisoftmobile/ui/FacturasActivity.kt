package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.databinding.ActivityFacturasBinding
import com.example.medisoftmobile.model.EstadoFactura
import com.example.medisoftmobile.model.Factura
import com.example.medisoftmobile.utils.SessionManager
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * Pantalla donde muestro el listado de facturas del cliente.
 *
 * Esta Activity se conecta con la API real (facturas.php) para traer
 * las facturas del usuario logueado desde la base de datos MySQL.
 *
 * Funcionalidades:
 *   - Carga las facturas del cliente desde el backend
 *   - Muestra estado de cada factura (pagada, adeudada, vencida, futura)
 *   - Permite navegar a la pantalla de Pagos para abonar una factura
 *   - Ordena las facturas por fecha de vencimiento
 *
 * Autor: Micaela Bugueyro
 */
class FacturasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFacturasBinding

    // Formato de fecha que usa la API ("yyyy-MM-dd")
    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private const val TAG = "FacturasActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFacturasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarUI()
        cargarFacturasDesdeAPI()
    }

    /**
     * Configuración inicial de la pantalla.
     *
     * Oculto la ActionBar para respetar el diseño de Medisoft
     * y configuro el botón de volver.
     */
    private fun configurarUI() {
        supportActionBar?.hide()

        binding.btnVolverFacturas.setOnClickListener {
            finish()
        }

        // Muestro el filtro actual
        binding.tvFiltroFacturas.text = "Viendo: Todas"
    }

    /**
     * Cargo las facturas del cliente desde la API.
     *
     * Hago una petición GET al endpoint facturas.php pasando el cliente_id
     * como parámetro. El backend devuelve un JSON con todas las facturas
     * del cliente ordenadas por fecha.
     */
    private fun cargarFacturasDesdeAPI() {
        Log.d(TAG, "=== CARGANDO FACTURAS DESDE API ===")

        // Obtengo el ID del cliente logueado
        val clienteId = SessionManager.getUserId().toInt()
        Log.d(TAG, "Cliente ID: $clienteId")

        if (clienteId <= 0) {
            Log.e(TAG, "Cliente no identificado")
            mostrarError("Usuario no identificado")
            return
        }

        // URL del endpoint con el parámetro cliente_id (así lo espera la API)
        val url = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/facturas.php?cliente_id=$clienteId"
        Log.d(TAG, "URL: $url")

        // Muestro estado de carga
        binding.tvFiltroFacturas.text = "Cargando facturas..."

        // Creo la cola de Volley
        val queue = Volley.newRequestQueue(this)

        // Request GET para obtener las facturas
        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                // Callback exitoso
                Log.d(TAG, "Respuesta recibida: $response")
                procesarRespuestaFacturas(response)
            },
            { error ->
                // Callback de error
                Log.e(TAG, "Error de red: ${error.message}")
                mostrarError("Error al cargar facturas: ${error.message}")
            }
        )

        // Agrego la request a la cola
        queue.add(request)
    }

    /**
     * Proceso la respuesta JSON del servidor y armo la lista de facturas.
     *
     * El backend devuelve un JSON con la estructura:
     * {
     *   "success": true,
     *   "ok": true,
     *   "data": [ ... array de facturas ... ]
     * }
     *
     * Cada factura tiene: id, cliente_id, numero, monto, estado, fecha_emision,
     * vencimiento, descripcion, pdf_url, etc.
     */
    private fun procesarRespuestaFacturas(response: String) {
        try {
            val json = JSONObject(response)

            // Verifico si la respuesta fue exitosa
            val success = json.optBoolean("success", false) || json.optBoolean("ok", false)

            if (!success) {
                val mensaje = json.optString("message", "Error del servidor")
                Log.e(TAG, "Respuesta con error: $mensaje")
                mostrarError(mensaje)
                return
            }

            // Obtengo el array de facturas
            val dataArray = json.optJSONArray("data") ?: json.optJSONArray("facturas")

            if (dataArray == null || dataArray.length() == 0) {
                Log.d(TAG, "No hay facturas para mostrar")
                binding.tvFiltroFacturas.text = "No tenés facturas registradas"
                binding.rvFacturas.visibility = View.GONE
                return
            }

            Log.d(TAG, "Cantidad de facturas: ${dataArray.length()}")

            // Convierto cada objeto JSON a un objeto Factura
            val listaFacturas = mutableListOf<Factura>()

            for (i in 0 until dataArray.length()) {
                val obj = dataArray.getJSONObject(i)

                // Mapeo el estado del string al enum
                val estadoStr = obj.optString("estado", "adeudada").lowercase()
                val estado = when (estadoStr) {
                    "pagada" -> EstadoFactura.PAGADA
                    "vencida" -> EstadoFactura.VENCIDA
                    "futura" -> EstadoFactura.FUTURA
                    else -> EstadoFactura.ADEUDADA
                }

                // Creo el objeto Factura
                val factura = Factura(
                    id = obj.getInt("id"),
                    clienteId = obj.optInt("cliente_id", 0),
                    numero = obj.optString("numero", ""),
                    monto = obj.optDouble("monto", 0.0),
                    estado = estado,
                    fechaEmision = obj.optString("fecha_emision", ""),
                    vencimiento = obj.optString("vencimiento", ""),
                    descripcion = obj.optString("descripcion", null),
                    pdfUrl = obj.optString("pdf_url", null)
                )

                listaFacturas.add(factura)
                Log.d(TAG, "Factura #$i: ID=${factura.id}, Numero=${factura.numero}, Estado=${factura.estado}")
            }

            // Ordeno las facturas por fecha de vencimiento (más reciente primero)
            val ordenadas = listaFacturas.sortedByDescending { factura ->
                try {
                    apiDateFormat.parse(factura.vencimiento)
                } catch (e: Exception) {
                    null
                }
            }

            // Muestro las facturas en el RecyclerView
            mostrarFacturas(ordenadas)

        } catch (e: Exception) {
            Log.e(TAG, "Error al procesar JSON: ${e.message}", e)
            mostrarError("Error al procesar datos: ${e.message}")
        }
    }

    /**
     * Configuro el RecyclerView con la lista de facturas.
     *
     * Cuando el usuario toca el botón "Pagar" en una factura,
     * lo redirijo a PagosActivity pasando los datos necesarios.
     */
    private fun mostrarFacturas(facturas: List<Factura>) {
        Log.d(TAG, "Mostrando ${facturas.size} facturas")

        // Actualizo el texto del filtro
        binding.tvFiltroFacturas.text = "Viendo: Todas (${facturas.size})"

        // Creo el adapter con el callback para el botón Pagar
        val adapter = FacturaAdapter(facturas) { factura ->

            // Obtengo el cliente actualmente logueado
            val clienteId = SessionManager.getUserId().toInt()

            Log.d(TAG, "Pagar factura: ID=${factura.id}, Monto=${factura.monto}")

            // Creo el Intent hacia la Activity de pagos
            val intent = Intent(this, PagosActivity::class.java).apply {
                putExtra("usuario_id", clienteId)
                putExtra("factura_id", factura.id)
                putExtra("monto", factura.monto)
            }

            startActivity(intent)
        }

        // Asigno el RecyclerView
        binding.rvFacturas.layoutManager = LinearLayoutManager(this)
        binding.rvFacturas.adapter = adapter
        binding.rvFacturas.visibility = View.VISIBLE
    }

    /**
     * Muestro un mensaje de error al usuario.
     */
    private fun mostrarError(mensaje: String) {
        Log.e(TAG, "Error: $mensaje")
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        binding.tvFiltroFacturas.text = "Error al cargar"
    }
}