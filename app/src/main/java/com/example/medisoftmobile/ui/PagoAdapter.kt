package com.example.medisoftmobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.medisoftmobile.R
import com.example.medisoftmobile.model.Pago
import java.util.Locale

/**
 * Adapter para listar los pagos del usuario.
 *
 * En esta clase manejo cómo se ve cada fila del historial de pagos.
 * Por cada pago muestro:
 *  - método de pago (transferencia, QR, etc.)
 *  - monto abonado
 *  - fecha del pago
 *  - estado (Aprobado / Pendiente / Rechazado)
 *
 * Este adaptador lo usa mi pantalla HistorialPagosActivity.
 * Trabajo directamente con los objetos Pago tal como vienen del backend
 * o desde Room (por eso mantienen snake_case).
 */
class PagoAdapter(
    private var pagos: List<Pago>
) : RecyclerView.Adapter<PagoAdapter.PagoViewHolder>() {

    /**
     * ViewHolder donde referencio los elementos de la vista del ítem:
     *  - tvMetodo  → texto con el método de pago
     *  - tvMonto   → monto formateado ($ 1500.00)
     *  - tvFecha   → fecha del pago según backend
     *  - tvEstado  → texto con el estado
     *  - viewEstado → barrita de color según estado
     */
    inner class PagoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMetodo: TextView = itemView.findViewById(R.id.tvMetodo)
        val tvMonto: TextView = itemView.findViewById(R.id.tvMonto)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
        val viewEstado: View = itemView.findViewById(R.id.viewEstado)
    }

    /**
     * Inflado del layout item_pago.xml.
     * Acá preparo cada "tarjeta" de la lista.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PagoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pago, parent, false)
        return PagoViewHolder(view)
    }

    /**
     * Enlazo cada objeto Pago con los elementos visuales de su fila.
     * Esto se ejecuta para cada posición de la lista.
     */
    override fun onBindViewHolder(holder: PagoViewHolder, position: Int) {
        val pago = pagos[position]

        // Método de pago en mayúsculas (ej: TRANSFERENCIA, QR, TARJETA)
        holder.tvMetodo.text = pago.metodo_pago.uppercase(Locale.getDefault())

        // Formateo del monto con dos decimales
        holder.tvMonto.text = String.format(Locale.getDefault(), "$ %.2f", pago.monto_pagado)

        // La fecha viene del backend tal cual, así que la muestro directo
        holder.tvFecha.text = pago.fecha_pago

        // Capitalizo el estado (ej: "aprobado" → "Aprobado")
        holder.tvEstado.text = pago.estado.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }

        // Selecciono color según el estado del pago
        // Aprobado → verde
        // Rechazado → rojo
        // Pendiente → amarillo
        val ctx = holder.itemView.context
        val colorRes = when (pago.estado.lowercase(Locale.getDefault())) {
            "aprobado" -> R.color.green
            "rechazado" -> R.color.red
            "pendiente" -> R.color.yellow
            else -> R.color.yellow // fallback
        }

        // Pinto la barrita lateral con el color correspondiente
        holder.viewEstado.background?.setTint(
            ContextCompat.getColor(ctx, colorRes)
        )
    }

    /**
     * Devuelvo cuántos pagos tiene la lista.
     */
    override fun getItemCount(): Int = pagos.size

    /**
     * Cuando recibo nuevos datos desde la API o desde Room,
     * reemplazo la lista actual y refresco el RecyclerView completo.
     */
    fun updateData(nuevos: List<Pago>) {
        pagos = nuevos
        notifyDataSetChanged()
    }
}
