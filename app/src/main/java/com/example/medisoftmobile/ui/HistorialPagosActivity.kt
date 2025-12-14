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
import com.example.medisoftmobile.databinding.ActivityHistorialPagosBinding
import com.example.medisoftmobile.model.Pago
import com.example.medisoftmobile.ui.adapter.PagoAdapter
import com.example.medisoftmobile.utils.SessionManager
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pantalla que muestra el historial de pagos del usuario.
 *
 * Acá listo todos los pagos que el usuario realizó, ya sea por
 * MercadoPago o transferencia manual. Cada pago muestra:
 *   - Método de pago
 *   - Monto pagado
 *   - Fecha del pago
 *   - Estado (aprobado, pendiente, rechazado)
 *
 * Los datos vienen del endpoint pagos_listar.php.
 *
 *
 */
class HistorialPagosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistorialPagosBinding
    private lateinit var adapter: PagoAdapter

    companion object {
        private const val TAG = "HistorialPagos"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistorialPagosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "Iniciando HistorialPagosActivity")

        // Configuro la pantalla
        configurarRecycler()
        configurarBotonVolver()
        cargarPagos()
    }

    /**
     * Configuro el RecyclerView para mostrar la lista de pagos.
     * Uso LinearLayout vertical y un adapter vacío que se actualiza
     * cuando recibo los datos de la API.
     */
    private fun configurarRecycler() {
        adapter = PagoAdapter(emptyList())
        binding.rvPagos.layoutManager = LinearLayoutManager(this)
        binding.rvPagos.adapter = adapter
    }

    /**
     * Configuro el botón para volver al inicio.
     * Uso flags para limpiar el stack y evitar Activities duplicadas.
     */
    private fun configurarBotonVolver() {
        binding.btnVolverInicioHistorial.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            finish()
        }
    }

    /**
     * Cargo la lista de pagos del usuario desde la API.
     *
     * Flujo:
     *   1. Obtengo el usuario_id desde SessionManager
     *   2. Hago POST a pagos_listar.php con el usuario_id
     *   3. Proceso el JSON de respuesta
     *   4. Actualizo el RecyclerView con los pagos
     */
    private fun cargarPagos() {
        val url = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/pagos_listar.php"

        // Obtengo el usuario actual
        val usuarioId = obtenerUsuarioIdActual()

        Log.d(TAG, "Cargando pagos para usuario: $usuarioId")

        // Valido que el usuario esté logueado
        if (usuarioId == -1) {
            Log.e(TAG, "Usuario no identificado")
            mostrarError("Usuario no identificado")
            return
        }

        // Muestro estado de carga
        binding.tvSinPagos.text = "Cargando pagos..."
        binding.tvSinPagos.visibility = View.VISIBLE
        binding.rvPagos.visibility = View.GONE

        val queue = Volley.newRequestQueue(this)

        // Request POST con Volley
        val request = object : StringRequest(
            Request.Method.POST,
            url,
            { response ->
                Log.d(TAG, "Respuesta recibida: $response")
                procesarRespuesta(response)
            },
            { error ->
                Log.e(TAG, "Error de red: ${error.message}")
                mostrarError(error.message ?: "Error de conexión")
            }
        ) {
            // Parámetros POST
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("usuario_id" to usuarioId.toString())
            }

            // Headers HTTP
            override fun getHeaders(): MutableMap<String, String> {
                return hashMapOf("Content-Type" to "application/x-www-form-urlencoded")
            }
        }

        queue.add(request)
    }

    /**
     * Proceso la respuesta JSON del servidor.
     * Convierto cada objeto del array a un objeto Pago y actualizo la UI.
     */
    private fun procesarRespuesta(response: String) {
        try {
            val json = JSONObject(response)
            val ok = json.optBoolean("ok", false)

            if (ok) {
                val dataArray: JSONArray = json.optJSONArray("data") ?: JSONArray()

                Log.d(TAG, "Pagos recibidos: ${dataArray.length()}")

                // Si no hay pagos, muestro mensaje
                if (dataArray.length() == 0) {
                    binding.tvSinPagos.text = "Aún no tenés pagos registrados"
                    binding.tvSinPagos.visibility = View.VISIBLE
                    binding.rvPagos.visibility = View.GONE
                    return
                }

                // Convierto JSON a lista de Pago
                val lista = mutableListOf<Pago>()

                for (i in 0 until dataArray.length()) {
                    val obj = dataArray.getJSONObject(i)

                    val pago = Pago(
                        id = obj.getInt("id"),
                        factura_id = obj.optInt("factura_id", 0),
                        usuario_id = obj.getInt("usuario_id"),
                        monto_pagado = obj.getDouble("monto_pagado"),
                        metodo_pago = obj.getString("metodo_pago"),
                        fecha_pago = obj.getString("fecha_pago"),
                        comprobante_path = if (obj.isNull("comprobante_path")) null
                        else obj.getString("comprobante_path"),
                        referencia_externa = if (obj.isNull("referencia_externa")) null
                        else obj.getString("referencia_externa"),
                        estado = obj.getString("estado"),
                        fecha_aprobacion = if (obj.isNull("fecha_aprobacion")) null
                        else obj.getString("fecha_aprobacion"),
                        factura_numero = if (obj.isNull("factura_numero")) null
                        else obj.getString("factura_numero"),
                        factura_total = if (obj.isNull("factura_total")) null
                        else obj.getDouble("factura_total"),
                        factura_vencimiento = if (obj.isNull("factura_vencimiento")) null
                        else obj.getString("factura_vencimiento")
                    )

                    lista.add(pago)
                }

                // Actualizo la UI
                binding.tvSinPagos.visibility = View.GONE
                binding.rvPagos.visibility = View.VISIBLE
                adapter.updateData(lista)

                Log.d(TAG, "Lista actualizada con ${lista.size} pagos")

            } else {
                val msg = json.optString("message", "Error del servidor")
                Log.e(TAG, "Error del servidor: $msg")
                mostrarError(msg)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error procesando JSON: ${e.message}")
            mostrarError("Error al procesar datos")
        }
    }

    /**
     * Muestro un mensaje de error en la UI.
     * Oculto el listado y muestro el texto de error.
     */
    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        binding.tvSinPagos.text = "Error al cargar\n$mensaje"
        binding.tvSinPagos.visibility = View.VISIBLE
        binding.rvPagos.visibility = View.GONE
    }

    /**
     * Obtengo el ID del usuario desde SessionManager.
     * Si es inválido (0 o negativo), retorno -1.
     */
    private fun obtenerUsuarioIdActual(): Int {
        val userId = SessionManager.getUserId()
        return if (userId > 0) userId.toInt() else -1
    }
}