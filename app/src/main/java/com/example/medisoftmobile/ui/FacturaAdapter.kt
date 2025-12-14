package com.example.medisoftmobile.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.medisoftmobile.R
import com.example.medisoftmobile.model.Factura
import com.example.medisoftmobile.model.EstadoFactura
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adaptador para mostrar las facturas del usuario.
 *
 * Este adapter se encarga de tomar la lista de facturas del backend
 * y mostrarlas en un RecyclerView, aplicando un diseño profesional
 * donde se destacan:
 *  - número de factura
 *  - fechas (emisión y vencimiento)
 *  - monto
 *  - estado (pagada, vencida, pendiente)
 *
 * También habilita el botón “Pagar” según corresponda,
 * de acuerdo al estado de cada factura.
 *
 * Lo mantengo simple porque la cantidad de facturas por usuario es baja
 * y no necesito optimización adicional como DiffUtil.
 */
class FacturaAdapter(
    private val facturas: List<Factura>,
    private val onPagarClick: (Factura) -> Unit   // Callback para manejar el pago desde la Activity
) : RecyclerView.Adapter<FacturaAdapter.ViewHolder>() {

    /**
     * ViewHolder que contiene las referencias a los elementos visuales
     * del diseño item_factura.xml
     *
     * Cada fila incluye:
     *  - número de factura
     *  - fechas
     *  - monto
     *  - estado (con color distintivo)
     *  - botón “Pagar” (según estado)
     */
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumero: TextView = view.findViewById(R.id.tvNumeroFactura)
        val tvEstado: TextView = view.findViewById(R.id.tvEstadoFactura)
        val tvFechaEmision: TextView = view.findViewById(R.id.tvFechaEmision)
        val tvFechaVencimiento: TextView = view.findViewById(R.id.tvFechaVencimiento)
        val tvMonto: TextView = view.findViewById(R.id.tvMontoFactura)
        val btnPagar: Button = view.findViewById(R.id.btnPagarFactura)
    }

    /**
     * Inflo la vista del ítem de factura usando el layout item_factura.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_factura, parent, false)
        return ViewHolder(view)
    }

    /**
     * Enlazo los datos de la factura con los elementos visuales.
     *
     * Este es el corazón del adapter: formateo fechas, monto y
     * determino la visibilidad y color del estado.
     */
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val factura = facturas[position]

        holder.tvNumero.text = "Factura #${factura.numero}"
        holder.tvFechaEmision.text = "Emisión: ${formatearFecha(factura.fechaEmision)}"
        holder.tvFechaVencimiento.text = "Vence: ${formatearFecha(factura.vencimiento)}"
        holder.tvMonto.text = "$ ${String.format("%,.2f", factura.monto)}"

        // ----------------------------------------------------
        // Manejo visual del estado con colores distintivos
        // ----------------------------------------------------
        when (factura.estado) {

            EstadoFactura.PAGADA -> {
                holder.tvEstado.text = "Pagada"
                holder.tvEstado.setTextColor(Color.parseColor("#2E7D32")) // Verde
                holder.btnPagar.visibility = View.GONE     // No se puede pagar algo ya pagado
            }

            EstadoFactura.VENCIDA -> {
                holder.tvEstado.text = "Vencida"
                holder.tvEstado.setTextColor(Color.parseColor("#C62828")) // Rojo
                holder.btnPagar.visibility = View.VISIBLE
                holder.btnPagar.text = "Pagar"
            }

            EstadoFactura.FUTURA,
            EstadoFactura.ADEUDADA -> {
                holder.tvEstado.text = "Pendiente"
                holder.tvEstado.setTextColor(Color.parseColor("#F9A825")) // Amarillo
                holder.btnPagar.visibility = View.VISIBLE
                holder.btnPagar.text = "Pagar"
            }
        }

        // Acción del botón "Pagar"
        holder.btnPagar.setOnClickListener {
            onPagarClick(factura)   // Delego el manejo del pago
        }
    }

    override fun getItemCount(): Int = facturas.size

    /**
     * Convierte fechas del formato de la API (yyyy-MM-dd)
     * al formato común para el usuario (dd/MM/yyyy).
     *
     * Si ocurre algún error de formato, devuelvo la fecha tal como vino.
     */
    private fun formatearFecha(fecha: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = parser.parse(fecha)
            formatter.format(date!!)
        } catch (e: Exception) {
            fecha
        }
    }
}
