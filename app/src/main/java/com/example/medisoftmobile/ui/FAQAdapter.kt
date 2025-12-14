package com.example.medisoftmobile.ui.ayuda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medisoftmobile.databinding.ItemFaqBinding
import com.example.medisoftmobile.model.FaqItem
/**
 * Adapter del listado de Preguntas Frecuentes (FAQ).
 *
 * Este adaptador se encarga de mostrar la lista de preguntas y respuestas
 * que recibo dinámicamente desde la API de Ayuda (ayuda.php).
 *
 * Cada tarjeta de FAQ funciona como un acordeón:
 *  - La pregunta siempre se muestra.
 *  - La respuesta permanece oculta inicialmente.
 *  - El usuario puede tocar la tarjeta para desplegar u ocultar la respuesta.
 *
 * Lo mantengo simple porque el número de preguntas no suele ser alto
 * y no es necesario implementar optimizaciones adicionales como DiffUtil.
 */
class FAQAdapter(
    private var items: List<FaqItem>  // 'var' permite actualizar la lista dinámicamente
) : RecyclerView.Adapter<FAQAdapter.FaqViewHolder>() {

    /**
     * ViewHolder que contiene las referencias del layout de cada ítem (ItemFaqBinding).
     * Uso ViewBinding para evitar findViewById y mejorar claridad y seguridad en el código.
     */
    inner class FaqViewHolder(val binding: ItemFaqBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * Inflo el layout correspondiente a cada tarjeta de FAQ.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FaqViewHolder {
        val binding = ItemFaqBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FaqViewHolder(binding)
    }

    /**
     * Vinculo los datos de la FAQ (pregunta + respuesta) con los elementos visuales.
     *
     * La respuesta queda oculta por defecto para que la interfaz se mantenga ordenada y limpia.
     * Luego, al tocar la tarjeta, alterno su visibilidad.
     */
    override fun onBindViewHolder(holder: FaqViewHolder, position: Int) {
        val item = items[position]

        with(holder.binding) {
            tvPregunta.text = item.pregunta
            tvRespuesta.text = item.respuesta

            // Respuesta oculta inicialmente para lograr efecto "acordeón"
            tvRespuesta.visibility = View.GONE

            // Al tocar el item, alterno visibilidad entre GONE ↔ VISIBLE
            root.setOnClickListener {
                tvRespuesta.visibility =
                    if (tvRespuesta.visibility == View.GONE) View.VISIBLE else View.GONE
            }
        }
    }

    /**
     * Devuelve la cantidad total de items en el listado.
     */
    override fun getItemCount(): Int = items.size

    /**
     * Permite actualizar la lista de preguntas frecuentes desde AyudaActivity.
     *
     * Como los datos provienen de la API, esta función reemplaza la lista actual
     * por una nueva y luego solicita refrescar la UI.
     */
    fun updateData(nuevosItems: List<FaqItem>) {
        items = nuevosItems
        notifyDataSetChanged()
    }
}
