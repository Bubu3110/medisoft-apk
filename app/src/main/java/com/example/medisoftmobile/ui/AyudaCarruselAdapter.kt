package com.example.medisoftmobile.ui.ayuda

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.medisoftmobile.R
import com.example.medisoftmobile.databinding.ItemAyudaSlideBinding

class AyudaCarruselAdapter(
    private var items: List<AyudaSlideRemote>
) : RecyclerView.Adapter<AyudaCarruselAdapter.CarruselViewHolder>() {

    /**
     * ViewHolder del carrusel.
     *
     * Uso ViewBinding (ItemAyudaSlideBinding) para acceder a las vistas del diseño
     * de cada slide del carrusel sin necesidad de usar findViewById.
     */
    inner class CarruselViewHolder(val binding: ItemAyudaSlideBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * Inflo el layout correspondiente a cada slide del carrusel.
     * Este método se ejecuta cuando RecyclerView necesita crear una nueva vista.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarruselViewHolder {
        val binding = ItemAyudaSlideBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CarruselViewHolder(binding)
    }

    /**
     * Enlazo los datos del slide con la vista.
     *
     * Para cada posición:
     *  - Selecciono el ícono correspondiente según el campo "orden".
     *  - Muestro el título y la descripción enviados por la API.
     *
     * El objetivo es que el carrusel sea simple, claro y fácil de mantener.
     */
    override fun onBindViewHolder(holder: CarruselViewHolder, position: Int) {
        val item = items[position]

        with(holder.binding) {

            // ✅ Seleccionar el ícono apropiado según el orden del slide
            // Esto me permite controlar visualmente qué icono mostrar sin depender de URLs externas.
            val iconRes = when (item.orden) {
                1 -> R.drawable.ic_ayuda_facturas
                2 -> R.drawable.ic_ayuda_pagos
                3 -> R.drawable.ic_ayuda_incidentes
                else -> R.drawable.ic_ayuda_facturas
            }
            imgAyuda.setImageResource(iconRes)

            // Textos dinámicos enviados desde el backend
            tvAyudaTitulo.text = item.titulo
            tvAyudaDescripcion.text = item.descripcion
        }
    }

    /**
     * Cantidad total de slides que tendrá el carrusel.
     */
    override fun getItemCount(): Int = items.size

    /**
     * Actualizo la lista interna del adapter cuando la API devuelve nuevos datos.
     * Uso notifyDataSetChanged() porque el carrusel tiene pocos elementos y
     * no necesito optimización avanzada con DiffUtil.
     */
    fun updateData(nuevosItems: List<AyudaSlideRemote>) {
        items = nuevosItems
        notifyDataSetChanged()
    }
}
