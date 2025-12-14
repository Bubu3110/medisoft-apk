package com.example.medisoftmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.medisoftmobile.repository.FacturaRepository

/**
 * Factory que uso para poder crear el FacturaViewModel
 * inyectándole mi FacturaRepository.
 */
class FacturaViewModelFactory(
    private val facturaRepository: FacturaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FacturaViewModel::class.java)) {
            return FacturaViewModel(facturaRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

