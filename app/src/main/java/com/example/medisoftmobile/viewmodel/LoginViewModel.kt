package com.example.medisoftmobile.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medisoftmobile.model.LoginResponse
import com.example.medisoftmobile.repository.AuthRepository
import kotlinx.coroutines.launch

/**
 * ViewModel del login.
 */
class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    /**
     * Ejecuta el login contra el repositorio.
     */
    fun login(emailOrDni: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginResult.value = authRepository.login(emailOrDni, password)
            _isLoading.value = false
        }
    }

    /**
     * Verifica si ya tengo sesión activa.
     */
    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()
}
