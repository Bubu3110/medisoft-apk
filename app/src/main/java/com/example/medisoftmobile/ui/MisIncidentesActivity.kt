package com.example.medisoftmobile.ui

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.databinding.ActivityMisIncidentesBinding
import com.example.medisoftmobile.model.Incidente
import com.example.medisoftmobile.ui.adapter.IncidenteAdapter
import com.example.medisoftmobile.utils.SessionManager
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pantalla donde muestro todos los incidentes que registró el usuario.
 *
 * Esta Activity consulta el backend usando Volley, trae la lista de incidentes
 * asociados al usuario logueado y los muestra en un RecyclerView usando
 * mi adaptador IncidenteAdapter.
 *
 * También agrego bastante logging porque me ayuda a depurar problemas
 * de conexión o de parseo del JSON.
 */
class MisIncidentesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMisIncidentesBinding
    private lateinit var adapter: IncidenteAdapter

    companion object {
        private const val TAG = "MisIncidentes"

        // Endpoint que devuelve los incidentes del usuario
        private const val URL_INCIDENTES =
            "https://medisoft.com.ar/medisoft_api/api/medisoft_api/listar_incidentes.php"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMisIncidentesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Logs útiles para validar que la sesión está funcionando
        Log.d(TAG, "onCreate - Iniciando MisIncidentesActivity")
        Log.d(TAG, "SessionManager.getUserId() = ${SessionManager.getUserId()}")

        configurarToolbar()
        configurarRecycler()
        cargarIncidentes()
    }

    /**
     * Configuro la flecha de volver del toolbar para cerrar la pantalla.
     */
    private fun configurarToolbar() {
        binding.toolbarMisIncidentes.setNavigationOnClickListener {
            Log.d(TAG, "Botón volver presionado")
            finish()
        }
    }

    /**
     * Inicializo el RecyclerView con el adapter vacío.
     * Más adelante, cuando traigo los datos del backend,
     * actualizo el adapter con updateData().
     */
    private fun configurarRecycler() {
        adapter = IncidenteAdapter(emptyList())
        binding.rvIncidentes.layoutManager = LinearLayoutManager(this)
        binding.rvIncidentes.adapter = adapter
        Log.d(TAG, "RecyclerView configurado")
    }

    /**
     * Acá hago la request al backend para traer la lista de incidentes.
     *
     * Todo el proceso incluye:
     *  - obtener el usuario actual,
     *  - armar el POST con usuario_id,
     *  - ejecutar la request con Volley,
     *  - parsear el JSON,
     *  - convertir cada registro a mi modelo Incidente,
     *  - cargar la lista en el adapter.
     */
    private fun cargarIncidentes() {
        val forceRecompile = "VERSION_2024_12_06_22_10" // solo para forzar recompilación en Android Studio
        Log.d(TAG, "🔥 Force recompile marker: $forceRecompile")

        Log.d(TAG, "=== FUNCIÓN cargarIncidentes() LLAMADA ===")
        Log.d(TAG, "URL: $URL_INCIDENTES")
        Log.d(TAG, "Llamando a obtenerUsuarioIdActual()...")

        val usuarioId = obtenerUsuarioIdActual()

        Log.d(TAG, "=== INICIANDO CARGA DE INCIDENTES ===")
        Log.d(TAG, "Usuario ID recibido: $usuarioId")
        Log.d(TAG, "¿Usuario ID es -1? ${usuarioId == -1}")

        // Si el usuario no está identificado, corto la ejecución
        if (usuarioId == -1) {
            Log.e(TAG, "❌ Usuario no identificado (ID = -1)")
            Toast.makeText(this, "Usuario inválido", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "✅ Usuario ID válido, continuando...")
        Log.d(TAG, "Creando Volley Queue...")

        val queue = Volley.newRequestQueue(this)

        Log.d(TAG, "Volley Queue creado, creando request...")

        // Armo la request con método POST
        val request = object : StringRequest(
            Request.Method.POST,
            URL_INCIDENTES,
            { response ->
                Log.d(TAG, "=== RESPUESTA RECIBIDA ===")
                Log.d(TAG, "Response completo: $response")

                try {
                    val json = JSONObject(response)
                    Log.d(TAG, "JSON parseado exitosamente")

                    val ok = json.optBoolean("ok", false)
                    Log.d(TAG, "Valor de 'ok': $ok")

                    if (ok) {
                        // Array de incidentes
                        val dataArray: JSONArray = json.optJSONArray("data") ?: JSONArray()

                        Log.d(TAG, "Array 'data' obtenido")
                        Log.d(TAG, "Cantidad de incidentes: ${dataArray.length()}")

                        if (dataArray.length() == 0) {
                            Log.d(TAG, "No hay incidentes en la respuesta")
                            Toast.makeText(
                                this,
                                "No tenés incidentes registrados",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            // Convierto cada objeto JSON en mi modelo Incidente
                            val lista = mutableListOf<Incidente>()

                            for (i in 0 until dataArray.length()) {
                                val obj = dataArray.getJSONObject(i)

                                Log.d(TAG, "Procesando incidente #$i:")
                                Log.d(TAG, "  - ID: ${obj.getInt("id")}")
                                Log.d(TAG, "  - Título: ${obj.getString("titulo")}")
                                Log.d(TAG, "  - Estado: ${obj.getString("estado")}")

                                val incidente = Incidente(
                                    id = obj.getInt("id"),
                                    cliente_id = if (obj.isNull("cliente_id")) null
                                    else obj.getInt("cliente_id"),
                                    usuario_id = obj.getInt("usuario_id"),
                                    titulo = obj.getString("titulo"),
                                    motivo = obj.getString("motivo"),
                                    tipo = obj.optString("tipo", ""),
                                    descripcion = obj.getString("descripcion"),
                                    adjunto_path = if (obj.isNull("adjunto_path")) null
                                    else obj.getString("adjunto_path"),
                                    estado = obj.getString("estado"),
                                    asignado_a = if (obj.isNull("asignado_a")) null
                                    else obj.getString("asignado_a"),
                                    fecha_creacion = obj.optString("fecha_creacion", null),
                                    fecha_cierre = obj.optString("fecha_cierre", null)
                                )

                                lista.add(incidente)
                            }

                            Log.d(TAG, "Total de incidentes procesados: ${lista.size}")

                            // Actualizo el RecyclerView con la lista final
                            adapter.updateData(lista)

                            Log.d(TAG, "RecyclerView actualizado con ${lista.size} incidentes")
                        }

                    } else {
                        // Si ok = false, muestro el mensaje que vino del backend
                        val msg = json.optString("message", "No se pudieron cargar los incidentes")
                        Log.e(TAG, "Respuesta con ok=false: $msg")
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "=== ERROR AL PARSEAR JSON ===", e)
                    Log.e(TAG, "Tipo de error: ${e.javaClass.simpleName}")
                    Log.e(TAG, "Mensaje: ${e.message}")
                    Log.e(TAG, "Response que causó el error: $response")
                    Toast.makeText(this, "Error al procesar datos", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e(TAG, "=== ERROR DE RED ===")
                Log.e(TAG, "Error: ${error.javaClass.simpleName}")
                Log.e(TAG, "Mensaje: ${error.message}")

                if (error.networkResponse != null) {
                    Log.e(TAG, "Código HTTP: ${error.networkResponse.statusCode}")
                    Log.e(TAG, "Response body: ${String(error.networkResponse.data)}")
                } else {
                    Log.e(TAG, "No hay networkResponse (posible timeout o sin conexión)")
                }

                Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        ) {
            // Parámetros POST que envío al backend
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf("usuario_id" to usuarioId.toString())
                Log.d(TAG, "Parámetros POST: $params")
                return params
            }

            // Headers de la request (form-urlencoded)
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Content-Type"] = "application/x-www-form-urlencoded"
                Log.d(TAG, "Headers: $headers")
                return headers
            }
        }

        Log.d(TAG, "Request creado, agregándolo a la cola...")
        queue.add(request)
        Log.d(TAG, "Request agregado a la cola de Volley exitosamente")
    }

    /**
     * Obtengo el usuario actual desde SessionManager.
     * Devuelvo -1 si no es válido.
     */
    private fun obtenerUsuarioIdActual(): Int {
        Log.d(TAG, "=== obtenerUsuarioIdActual() LLAMADO ===")

        val userId = SessionManager.getUserId()
        Log.d(TAG, "SessionManager.getUserId() devolvió: $userId (tipo: Long)")

        val userIdInt = userId.toInt()
        Log.d(TAG, "Convertido a Int: $userIdInt")
        Log.d(TAG, "¿Es cero o negativo? ${userIdInt <= 0}")

        return userIdInt
    }
}
