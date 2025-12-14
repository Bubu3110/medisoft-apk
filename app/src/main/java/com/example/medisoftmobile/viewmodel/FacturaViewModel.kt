package com.example.medisoftmobile.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medisoftmobile.model.EstadoFactura
import com.example.medisoftmobile.model.Factura
import com.example.medisoftmobile.repository.FacturaRepository
import kotlinx.coroutines.launch

/**
 * En este ViewModel manejo toda la lógica de facturas para la UI.
 * De esta forma separo la vista de la lógica de negocio.
 */
class FacturaViewModel(
    private val facturaRepository: FacturaRepository
) : ViewModel() {

    /** Lista de facturas que expongo a la UI. */
    private val _facturas = MutableLiveData<List<Factura>>()
    val facturas: LiveData<List<Factura>> get() = _facturas

    /** Mensaje de error en caso de que algo falle al cargar. */
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    /** Flag para que la UI sepa cuándo mostrar un loader. */
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    /**
     * Cargo las facturas desde el repositorio.
     * Acá puedo aplicar filtros por estado, mes y año.
     */
    fun loadFacturas(
        estado: EstadoFactura? = null,
        mes: Int? = null,
        anio: Int? = null,
        forceRefresh: Boolean = false
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = facturaRepository.getFacturas()

            result.fold(
                onSuccess = { list ->
                    // Aplico filtro por estado si me lo piden.
                    val filtradas = if (estado != null) {
                        list.filter { it.estado == estado }
                    } else {
                        list
                    }

                    _facturas.value = filtradas
                    _isLoading.value = false
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Error al obtener facturas"
                    _isLoading.value = false
                }
            )
        }
    }

    /**
     * Descargo el PDF de una factura.
     * El resultado (éxito o error) lo devuelvo por callback para que la UI
     * decida qué hacer (guardar archivo, abrir visor, mostrar error, etc.).
     */
    fun downloadPdf(facturaId: Int, callback: (Result<ByteArray>) -> Unit) {
        viewModelScope.launch {
            val result = facturaRepository.downloadFacturaPdf(facturaId)
            callback(result)
        }
    }
}
