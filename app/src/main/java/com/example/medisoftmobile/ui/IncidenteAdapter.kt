package com.example.medisoftmobile.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.medisoftmobile.R
import com.example.medisoftmobile.databinding.ItemIncidenteBinding
import com.example.medisoftmobile.model.Incidente

/**
 * Adaptador para la lista de incidentes.
 *
 * Acá muestro cada incidente resumido en una tarjeta:
 *  - Título del incidente
 *  - Motivo + tipo
 *  - Descripción corta
 *  - Estado + fecha de creación
 *  - Barra lateral con color según el estado
 *
 * Todo esto se ve en MisIncidentesActivity.
 */
class IncidenteAdapter(
    private var incidentes: List<Incidente>
) : RecyclerView.Adapter<IncidenteAdapter.IncidenteViewHolder>() {

    /**
     * ViewHolder donde guardo el binding de cada item.
     * Usar ViewBinding evita findViewById y hace el código más seguro y legible.
     */
    inner class IncidenteViewHolder(val binding: ItemIncidenteBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * Inflo el layout del ítem (item_incidente.xml) y lo
     * envuelvo dentro del ViewHolder para poder reutilizarlo.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncidenteViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemIncidenteBinding.inflate(inflater, parent, false)
        return IncidenteViewHolder(binding)
    }

    /**
     * Enlazo los datos de un incidente con las vistas del ítem.
     * Cada posición corresponde a un incidente de la lista.
     */
    override fun onBindViewHolder(holder: IncidenteViewHolder, position: Int) {
        val incidente = incidentes[position]

        with(holder.binding) {

            // Título del incidente
            tvTituloIncidenteItem.text = incidente.titulo

            // Motivo + tipo (se concatenan para mostrar ambos juntos)
            tvMotivoTipo.text = "${incidente.motivo} • ${incidente.tipo}"

            // Descripción del incidente
            tvDescripcionIncidenteItem.text = incidente.descripcion

            // Estado + fecha de creación (fecha opcional)
            tvEstadoFecha.text = buildString {
                append(incidente.estado)
                if (!incidente.fecha_creacion.isNullOrBlank()) {
                    append(" • ")
                    append(incidente.fecha_creacion)
                }
            }

            // Según el estado del incidente, selecciono un color para la barra lateral
            val context = root.context
            val color = when (incidente.estado.lowercase()) {

                "pendiente" ->        // Incidente recién creado → amarillo
                    ContextCompat.getColor(context, R.color.yellow)

                "en_proceso" ->       // Se está trabajando en el incidente → azul/primario
                    ContextCompat.getColor(context, R.color.md_primary)

                "resuelto",
                "cerrado" ->          // Resuelto o finalizado → verde
                    ContextCompat.getColor(context, R.color.green)

                // Si aparece otro estado, aplico el color primario por defecto
                else ->
                    ContextCompat.getColor(context, R.color.md_primary)
            }

            // Pinto la barra lateral usando el color definido
            vEstadoIncidente.background.setTint(color)
        }
    }

    /**
     * Cantidad de incidentes visibles en el RecyclerView.
     */
    override fun getItemCount(): Int = incidentes.size

    /**
     * Cuando llegan nuevos datos desde el backend,
     * reemplazo la lista y refresco el RecyclerView completo.
     */
    fun updateData(nuevos: List<Incidente>) {
        incidentes = nuevos
        notifyDataSetChanged()
    }
}
