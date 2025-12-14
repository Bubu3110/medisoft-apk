package com.example.medisoftmobile.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medisoftmobile.repository.AuthRepository
import kotlinx.coroutines.launch

/**
 * En este ViewModel manejo toda la lógica del registro de CLIENTES.
 */
class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _registerResult = MutableLiveData<Result<String>>()
    val registerResult: LiveData<Result<String>> = _registerResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun register(
        nombre: String,
        email: String,
        dni: String,          // parámetro se llama dni pero pasa el CUIT
        telefono: String?,
        password: String,
        passwordConfirmation: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val result = authRepository.register(
                    nombre,
                    email,
                    dni,
                    telefono,
                    password,
                    passwordConfirmation
                )
                _registerResult.value = result
            } catch (e: Exception) {
                _registerResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
