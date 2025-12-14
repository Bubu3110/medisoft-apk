package com.example.medisoftmobile.ui

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.medisoftmobile.databinding.ActivityAyudaBinding
import com.example.medisoftmobile.model.FaqItem
import com.example.medisoftmobile.ui.ayuda.AyudaCarruselAdapter
import com.example.medisoftmobile.ui.ayuda.AyudaSlideRemote
import com.example.medisoftmobile.ui.ayuda.FAQAdapter
import com.google.android.material.tabs.TabLayoutMediator
import org.json.JSONObject

/**
 * AyudaActivity - Pantalla de ayuda con carrusel y FAQ.
 * Carga contenido dinámico desde el endpoint ayuda.php
 *
 * En esta Activity muestro al usuario:
 *  - Un carrusel con imágenes y mensajes (tips/banners de ayuda).
 *  - Una lista de preguntas frecuentes (FAQ) con sus respuestas.
 *
 * Todo el contenido se obtiene de forma dinámica desde mi backend,
 * a través del endpoint `ayuda.php`, por lo que puedo actualizar
 * los textos e imágenes sin necesidad de publicar una nueva versión
 * de la app.
 */
class AyudaActivity : AppCompatActivity() {

    // ViewBinding para acceder de forma segura a las vistas del layout
    private lateinit var binding: ActivityAyudaBinding

    // Adapter para el carrusel (ViewPager2)
    private lateinit var carruselAdapter: AyudaCarruselAdapter

    // Adapter para la lista de preguntas frecuentes (RecyclerView)
    private lateinit var faqAdapter: FAQAdapter

    companion object {
        private const val TAG = "AyudaActivity"

        // URL del endpoint que devuelve el contenido de ayuda (carrusel + FAQ)
        private const val URL_AYUDA = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/ayuda.php"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAyudaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar toolbar como ActionBar de la pantalla de ayuda
        setSupportActionBar(binding.toolbarAyuda)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)   // Mostrar flecha de volver
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Click en la flecha de volver → navego hacia atrás en el stack
        binding.toolbarAyuda.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Inicializar adapters con listas vacías.
        // Luego, cuando reciba los datos del backend, los voy a actualizar.
        carruselAdapter = AyudaCarruselAdapter(emptyList())
        faqAdapter = FAQAdapter(emptyList())

        // Configurar ViewPager2 para el carrusel de ayuda
        binding.viewPagerAyuda.adapter = carruselAdapter

        // ✅ Conectar TabLayout con ViewPager2 para los dots indicadores
        // Esto me permite mostrar los puntitos debajo del carrusel indicando la posición actual.
        TabLayoutMediator(binding.tabDotsAyuda, binding.viewPagerAyuda) { _, _ ->
            // No necesitamos configurar nada, solo conectar
        }.attach()

        // Configurar RecyclerView para la sección de preguntas frecuentes
        binding.rvFaqAyuda.apply {
            layoutManager = LinearLayoutManager(this@AyudaActivity)
            adapter = faqAdapter
        }

        // Cargar datos desde la API (carrusel + FAQ)
        cargarDatosDeAyuda()
    }

    /**
     * Carga los datos de ayuda (carrusel + FAQ) desde el endpoint.
     *
     * Flujo:
     *  1) Hago una petición GET a URL_AYUDA usando Volley (StringRequest).
     *  2) El backend responde con un JSON que contiene dos arrays:
     *       - "carrusel": lista de slides para el ViewPager.
     *       - "faq": lista de preguntas frecuentes.
     *  3) Parseo el JSON y lo convierto a listas de AyudaSlideRemote y FaqItem.
     *  4) Actualizo los adapters para refrescar la UI.
     */
    private fun cargarDatosDeAyuda() {
        Log.d(TAG, "Cargando datos de ayuda desde: $URL_AYUDA")

        val request = StringRequest(
            Request.Method.GET,
            URL_AYUDA,
            { response ->
                try {
                    Log.d(TAG, "Respuesta recibida: $response")

                    val json = JSONObject(response)

                    // -------------------------------
                    // Procesar carrusel (array "carrusel")
                    // -------------------------------
                    val carruselArray = json.getJSONArray("carrusel")
                    val carruselList = mutableListOf<AyudaSlideRemote>()

                    for (i in 0 until carruselArray.length()) {
                        val item = carruselArray.getJSONObject(i)
                        carruselList.add(
                            AyudaSlideRemote(
                                id = item.getInt("id"),
                                titulo = item.getString("titulo"),
                                descripcion = item.getString("descripcion"),
                                imagenUrl = item.getString("imagenUrl"),
                                orden = item.getInt("orden")
                            )
                        )
                    }

                    // -------------------------------
                    // Procesar preguntas frecuentes (array "faq")
                    // -------------------------------
                    val faqArray = json.getJSONArray("faq")
                    val faqList = mutableListOf<FaqItem>()

                    for (i in 0 until faqArray.length()) {
                        val item = faqArray.getJSONObject(i)
                        faqList.add(
                            FaqItem(
                                id = item.getInt("id"),
                                pregunta = item.getString("pregunta"),
                                respuesta = item.getString("respuesta"),
                                orden = item.getInt("orden")
                            )
                        )
                    }

                    Log.d(TAG, "Carrusel: ${carruselList.size} items, FAQ: ${faqList.size} items")

                    // ✅ Actualizar adapters con los datos obtenidos del backend
                    carruselAdapter.updateData(carruselList)
                    faqAdapter.updateData(faqList)

                } catch (e: Exception) {
                    // Cualquier problema de parsing de JSON lo capturo acá
                    Log.e(TAG, "Error al procesar respuesta: ${e.message}", e)
                    Toast.makeText(
                        this,
                        "Error al cargar datos de ayuda",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            { error ->
                // Error de red o de conexión con el servidor
                Log.e(TAG, "Error en la petición: ${error.message}", error)
                Toast.makeText(
                    this,
                    "Error de conexión al cargar ayuda",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        // Agregar request a la cola de Volley para que se ejecute.
        // De esta forma no manejo los hilos manualmente.
        Volley.newRequestQueue(this).add(request)
    }
}