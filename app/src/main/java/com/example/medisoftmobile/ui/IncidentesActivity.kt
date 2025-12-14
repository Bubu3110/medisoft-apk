package com.example.medisoftmobile.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.HttpHeaderParser
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.databinding.ActivityIncidentesBinding
import com.example.medisoftmobile.utils.SessionManager
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

/**
 * Pantalla para registrar un nuevo incidente.
 *
 * Desde acá el afiliado puede:
 *  - Completar título, motivo, tipo y descripción del incidente.
 *  - Adjuntar un archivo opcional (imagen, PDF, etc.).
 *  - Enviar el incidente al backend de Medisoft.
 *  - Acceder a la lista de incidentes ya creados.
 */
class IncidentesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIncidentesBinding

    // URI del archivo adjunto seleccionado (si el usuario agrega uno)
    private var adjuntoUri: Uri? = null

    // Nombre del archivo adjunto (para mostrarlo en la UI y enviarlo al backend)
    private var adjuntoNombre: String? = null

    /**
     * Activity Result Launcher para seleccionar un archivo del dispositivo.
     * Uso ACTION_GET_CONTENT y, si el usuario elige algo, guardo la URI y el nombre.
     */
    private val pickFile = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                adjuntoUri = uri
                adjuntoNombre = getFileName(uri) ?: "adjunto.jpg"
                binding.tvAdjuntoNombre.text = adjuntoNombre
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIncidentesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuro la toolbar, el spinner de motivo y los botones
        configurarToolbar()
        configurarMotivoSpinner()
        configurarBotones()
    }

    /**
     * Configuro la flecha de la toolbar para que cierre la Activity.
     */
    private fun configurarToolbar() {
        binding.toolbarIncidentes.setNavigationOnClickListener { finish() }
    }

    /**
     * Configuro el spinner de motivo con tres opciones predefinidas.
     * Esto evita que el usuario tenga que escribir el motivo a mano.
     */
    private fun configurarMotivoSpinner() {
        val motivos = arrayOf("Consulta", "Defecto", "Nuevo requerimiento")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, motivos).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spMotivo.adapter = adapter
    }

    /**
     * Configuro los botones principales de la pantalla:
     *  - Adjuntar archivo
     *  - Guardar incidente
     *  - Ver lista de incidentes
     */
    private fun configurarBotones() {

        // Botón para abrir el selector de archivos
        binding.btnAdjuntar.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*" }
            pickFile.launch(intent)
        }

        // Botón para enviar el incidente al servidor
        binding.btnGuardarIncidente.setOnClickListener {
            enviarIncidente()
        }

        // Botón para ir a la lista de incidentes ya generados
        binding.btnMisIncidentes.setOnClickListener {
            startActivity(Intent(this, MisIncidentesActivity::class.java))
        }
    }

    /**
     * Valido los datos ingresados y creo el request Multipart para
     * enviar el incidente (con o sin adjunto) al backend.
     */
    private fun enviarIncidente() {
        val usuarioId = SessionManager.getUserId()
        if (usuarioId <= 0) {
            Toast.makeText(this, "Error de sesión: usuario no válido", Toast.LENGTH_LONG).show()
            return
        }

        val titulo = binding.etTitulo.text.toString().trim()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val tipo = binding.etTipo.text.toString().trim()
        val motivo = binding.spMotivo.selectedItem?.toString() ?: ""

        // Validación mínima de campos obligatorios
        if (titulo.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Completá título y descripción", Toast.LENGTH_LONG).show()
            return
        }

        // Endpoint del backend que recibe el incidente
        val url = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/registrar_incidente.php"

        // Armo el request multipart (texto + archivo opcional)
        val request = MultipartRequest(
            method = Request.Method.POST,
            url = url,
            listener = { response ->
                try {
                    val responseString = String(response.data)
                    val json = JSONObject(responseString)

                    if (json.optBoolean("success", false)) {
                        Toast.makeText(this, "Incidente creado con éxito", Toast.LENGTH_LONG).show()
                        // Si todo salió bien, cierro la pantalla
                        finish()
                    } else {
                        val message = json.optString("message", "Error del servidor")
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta del servidor", Toast.LENGTH_LONG).show()
                }
            },
            errorListener = { error ->
                val errorMsg = when {
                    error.networkResponse != null -> {
                        // Si el servidor respondió con código HTTP, lo muestro
                        "Error del servidor: ${error.networkResponse.statusCode}"
                    }
                    error.message != null -> error.message!!
                    else -> "Error de conexión desconocido"
                }
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }
        ).apply {
            // Parámetros obligatorios del incidente
            addStringParam("usuario_id", usuarioId.toString())
            addStringParam("titulo", titulo)
            addStringParam("motivo", motivo)
            addStringParam("tipo", tipo)
            addStringParam("descripcion", descripcion)

            // Cliente de prueba forzado para el entorno de demo
            addStringParam("cliente_id_forzado", "6") // Cliente de prueba (Test SA)

            // Si el usuario adjuntó un archivo, lo agrego al multipart
            adjuntoUri?.let { uri ->
                try {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = stream.readBytes()
                        val fileName = adjuntoNombre ?: "adjunto.jpg"
                        val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
                        addFile("adjunto", fileName, bytes, mimeType)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // Envío el request usando Volley
        Volley.newRequestQueue(this).add(request)
    }

    /**
     * Obtengo el nombre legible del archivo a partir de la Uri.
     * Si algo falla, devuelvo un nombre por defecto.
     */
    private fun getFileName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex != -1) cursor.getString(nameIndex) else null
            }
        } catch (e: Exception) {
            null
        } ?: "adjunto.jpg"
    }
}

/**
 * Clase MultipartRequest:
 * Request personalizado de Volley para enviar formularios multipart/form-data
 * que combinan campos de texto y archivos binarios (adjuntos).
 */
class MultipartRequest(
    method: Int,
    url: String,
    private val listener: Response.Listener<NetworkResponse>,
    private val errorListener: Response.ErrorListener
) : Request<NetworkResponse>(method, url, errorListener) {

    // Delimitador usado en el cuerpo multipart
    private val boundary = "Boundary-${System.currentTimeMillis()}"
    private val lineEnd = "\r\n"

    // Mapas internos para parámetros de texto y archivos
    private val params = HashMap<String, String>()
    private val files = HashMap<String, FilePart>()

    /**
     * Agrego un campo de texto al multipart.
     */
    fun addStringParam(name: String, value: String) {
        params[name] = value
    }

    /**
     * Agrego un archivo al multipart:
     *  - name: nombre del campo (ej: "adjunto")
     *  - fileName: nombre del archivo que verá el backend
     *  - data: contenido binario
     *  - mimeType: tipo de contenido (image/jpeg, application/pdf, etc.)
     */
    fun addFile(name: String, fileName: String, data: ByteArray, mimeType: String) {
        files[name] = FilePart(fileName, data, mimeType)
    }

    /**
     * Content-Type para indicar que este request es multipart/form-data.
     */
    override fun getBodyContentType() = "multipart/form-data;boundary=$boundary"

    /**
     * Construyo manualmente el cuerpo HTTP respetando el formato multipart:
     *  - Cada campo de texto con su cabecera Content-Disposition.
     *  - Cada archivo con filename y Content-Type.
     *  - Cierro con el boundary final.
     */
    override fun getBody(): ByteArray {
        val bos = ByteArrayOutputStream()
        val dos = DataOutputStream(bos)

        // Campos de texto
        params.forEach { (key, value) ->
            dos.writeBytes("--$boundary$lineEnd")
            dos.writeBytes("Content-Disposition: form-data; name=\"$key\"$lineEnd$lineEnd")
            dos.writeBytes("$value$lineEnd")
        }

        // Archivos adjuntos
        files.forEach { (key, filePart) ->
            dos.writeBytes("--$boundary$lineEnd")
            dos.writeBytes("Content-Disposition: form-data; name=\"$key\"; filename=\"${filePart.fileName}\"$lineEnd")
            dos.writeBytes("Content-Type: ${filePart.mimeType}$lineEnd$lineEnd")
            dos.write(filePart.data)
            dos.writeBytes(lineEnd)
        }

        // Cierro el boundary
        dos.writeBytes("--$boundary--$lineEnd")
        dos.flush()
        return bos.toByteArray()
    }

    /**
     * Convierto la respuesta cruda de la red en un NetworkResponse de Volley.
     */
    override fun parseNetworkResponse(response: NetworkResponse) =
        Response.success(response, HttpHeaderParser.parseCacheHeaders(response))

    /**
     * Entrego la respuesta al listener que pasé en el constructor.
     */
    override fun deliverResponse(response: NetworkResponse) = listener.onResponse(response)
}

/**
 * Representa un archivo que se adjunta en el multipart:
 *  - fileName: nombre del archivo
 *  - data: contenido en bytes
 *  - mimeType: tipo MIME (image/png, application/pdf, etc.)
 */
data class FilePart(val fileName: String, val data: ByteArray, val mimeType: String)
