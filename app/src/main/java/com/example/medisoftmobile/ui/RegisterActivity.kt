package com.example.medisoftmobile.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.medisoftmobile.MedisoftApplication
import com.example.medisoftmobile.databinding.ActivityRegisterBinding
import com.example.medisoftmobile.viewmodel.RegisterViewModel
import com.example.medisoftmobile.viewmodel.RegisterViewModelFactory

/**
 * Pantalla de registro de Medisoft.
 *
 * Acá permito que el cliente (afiliado) se registre usando:
 *  - Nombre / Razón social
 *  - Email
 *  - DNI o CUIT/CUIL (7, 8 o 11 dígitos)
 *  - Teléfono (opcional)
 *  - Contraseña + confirmación
 *
 * Los datos van al backend y quedan pendientes de activación por mail.
 * Toda la lógica de red la delego al RegisterViewModel / AuthRepository.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    /**
     * Obtengo el ViewModel usando una factory que recibe mi AuthRepository,
     * que a su vez está inicializado en MedisoftApplication.
     *
     * De esta forma separo la lógica de UI (Activity) de la lógica de negocio
     * (validación en servidor, llamadas a la API, etc.).
     */
    private val viewModel: RegisterViewModel by viewModels {
        RegisterViewModelFactory((application as MedisoftApplication).authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuro listeners de botones y observadores del ViewModel
        setupUI()
        observeViewModel()
    }

    /**
     * Listeners de botones principales de la pantalla:
     *  - btnRegister: intenta registrar al usuario.
     *  - tvLogin: vuelve a la pantalla de login.
     */
    private fun setupUI() {
        binding.btnRegister.setOnClickListener {
            performRegister()
        }

        binding.tvLogin.setOnClickListener {
            finish() // Vuelve al login (cierro la Activity actual)
        }
    }

    /**
     * Tomo los datos del formulario, los limpio (trim)
     * y llamo a la función de validación.
     *
     * Si la validación es correcta, disparo el registro a través del ViewModel.
     */
    private fun performRegister() {
        val nombre = binding.etNombre.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val dniOCuit = binding.etDni.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val passwordConfirmation = binding.etPassword.text.toString()

        if (validateInputs(nombre, email, dniOCuit, telefono, password, passwordConfirmation)) {
            viewModel.register(
                nombre = nombre,
                email = email,
                dni = dniOCuit,
                // Si el teléfono viene vacío, mando null para que el backend lo trate como opcional
                telefono = if (telefono.isEmpty()) null else telefono,
                password = password,
                passwordConfirmation = passwordConfirmation
            )
        }
    }

    /**
     * Validación de campos.
     * Acepto DNI o CUIT/CUIL (7, 8 o 11 dígitos).
     *
     * Acá hago toda la validación del lado del cliente:
     *  - Campos obligatorios no vacíos
     *  - Email con formato válido
     *  - Documento con longitud correcta
     *  - Teléfono opcional pero con formato específico si se completa
     *  - Password mínima de 6 caracteres
     *  - Confirmación igual a la password
     */
    private fun validateInputs(
        nombre: String,
        email: String,
        dniOCuit: String,
        telefono: String,
        password: String,
        passwordConfirmation: String
    ): Boolean {
        var isValid = true

        // Nombre / Razón social
        if (nombre.isEmpty()) {
            binding.tilNombre.error = "Ingresá tu nombre o razón social"
            isValid = false
        } else binding.tilNombre.error = null

        // Email
        if (email.isEmpty()) {
            binding.tilEmail.error = "Ingresá un email"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email inválido"
            isValid = false
        } else binding.tilEmail.error = null

        // DNI/CUIT/CUIL (7, 8 o 11 dígitos)
        if (dniOCuit.isEmpty()) {
            binding.tilDni.error = "Ingresá DNI o CUIT/CUIL"
            isValid = false
        } else if (
            !dniOCuit.matches(Regex("^\\d{7,8}$")) &&
            !dniOCuit.matches(Regex("^\\d{11}$"))
        ) {
            // Si no cumple ni 7-8 ni 11 dígitos, marco error
            binding.tilDni.error = "Debe tener 7, 8 o 11 dígitos"
            isValid = false
        } else binding.tilDni.error = null

        // Teléfono (opcional)
        if (telefono.isNotEmpty()) {
            // Limpio el teléfono dejando solo dígitos y el +
            val clean = telefono.replace(Regex("[^\\d+]"), "")

            // Acepto dos formatos típicos:
            //  - +54 9 11 ... (formato internacional)
            //  - 11........   (número local sin prefijo país)
            if (!clean.matches(Regex("^\\+54[0-9]{10,12}\$|^11[0-9]{8}\$"))) {
                binding.tilTelefono.error = "Formato: +5491123456789 o 1123456789"
                isValid = false
            } else binding.tilTelefono.error = null
        } else binding.tilTelefono.error = null

        // Contraseña
        if (password.length < 6) {
            binding.tilPassword.error = "Mínimo 6 caracteres"
            isValid = false
        } else binding.tilPassword.error = null

        // Confirmación de contraseña
        if (password != passwordConfirmation) {
            binding.tilPasswordConfirmation.error = "Las contraseñas no coinciden"
            isValid = false
        } else binding.tilPasswordConfirmation.error = null

        return isValid
    }

    /**
     * Observadores del ViewModel.
     *
     * - registerResult: resultado del intento de registro (éxito o error)
     * - isLoading: manejo del estado de carga para deshabilitar el botón
     *   y mostrar el ProgressBar mientras se hace la request.
     */
    private fun observeViewModel() {
        viewModel.registerResult.observe(this) { result ->
            result.fold(
                onSuccess = { msg ->
                    // Si el backend respondió OK, muestro el mensaje
                    // (por ejemplo: "Registro exitoso. Revisá tu email")
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    // Vuelvo al login después del registro
                    finish()
                },
                onFailure = { ex ->
                    // Si falló, muestro el mensaje de error que vino del backend
                    Toast.makeText(
                        this,
                        ex.message ?: "Error al registrar",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }

        viewModel.isLoading.observe(this) { loading ->
            // Mientras se está registrando, deshabilito el botón
            binding.btnRegister.isEnabled = !loading
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }
    }
}
