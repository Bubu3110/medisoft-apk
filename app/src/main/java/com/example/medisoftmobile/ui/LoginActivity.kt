package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.medisoftmobile.MedisoftApplication
import com.example.medisoftmobile.R
import com.example.medisoftmobile.databinding.ActivityLoginBinding
import com.example.medisoftmobile.viewmodel.LoginViewModel
import com.example.medisoftmobile.viewmodel.LoginViewModelFactory
import com.example.medisoftmobile.utils.SessionManager
import java.util.Locale

/**
 * Pantalla de login de Medisoft.
 *
 * Desde acá el afiliado puede ingresar con:
 *  - DNI (7-8 dígitos) o CUIT (11 dígitos) o Email
 *  - Contraseña
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    // ViewModel de login, inyectando el AuthRepository desde la clase Application
    private val viewModel: LoginViewModel by viewModels {
        val app = application as MedisoftApplication
        LoginViewModelFactory(app.authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Siempre que abro el login limpio la sesión anterior para evitar estados residuales
        SessionManager.clear()

        // Inflo el layout con ViewBinding
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuro listeners de la UI
        setupUI()
        // Observo los estados del ViewModel (resultado de login y loading)
        observeViewModel()
        // Inicio una animación suave en el logo para darle vida a la pantalla
        startLogoPulseAnimation()
    }

    /**
     * Configuro toda la interacción de la pantalla:
     *  - Botón de login
     *  - Link a registro
     *  - Link a "Olvidaste tu contraseña"
     *  - Cambio de idioma
     */
    private fun setupUI() {

        // Al tocar "Iniciar sesión", valido campos y disparo el login
        binding.btnLogin.setOnClickListener { performLogin() }

        // Link hacia la pantalla de registro
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Link hacia recuperación de contraseña
        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Actualizo el texto del botón de idioma según el idioma actual
        updateLanguageButtonLabel()

        // Toggle de idioma ES ↔ EN
        binding.btnChangeLanguage.setOnClickListener {
            toggleLanguage()
        }
    }

    /**
     * Toma los datos ingresados, valida y, si es correcto,
     * delega el login al ViewModel.
     */
    private fun performLogin() {
        val dniOrEmail = binding.etDniOrEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (validateInputs(dniOrEmail, password)) {
            // Si las validaciones pasan, llamo al ViewModel
            viewModel.login(dniOrEmail, password)
        }
    }

    /**
     * Valido que el usuario haya ingresado un identificador válido
     * (DNI/CUIT o Email) y una contraseña con un mínimo de seguridad.
     */
    private fun validateInputs(dniOrEmail: String, password: String): Boolean {
        var isValid = true

        // Validación del campo DNI/CUIT/Email
        if (dniOrEmail.isEmpty()) {
            binding.tilDniOrEmail.error = "Ingresá tu DNI, CUIT o Email"
            isValid = false
        } else if (dniOrEmail.contains("@")) {
            // Si contiene @, lo trato como email
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(dniOrEmail).matches()) {
                binding.tilDniOrEmail.error = "Email inválido"
                isValid = false
            } else binding.tilDniOrEmail.error = null
        } else {
            // Caso DNI (7-8 dígitos) o CUIT (11 dígitos)
            if (!dniOrEmail.matches(Regex("^\\d{7,8}$")) && !dniOrEmail.matches(Regex("^\\d{11}$"))) {
                binding.tilDniOrEmail.error = "DNI debe tener 7-8 dígitos o CUIT 11 dígitos"
                isValid = false
            } else binding.tilDniOrEmail.error = null
        }

        // Validación de contraseña
        if (password.isEmpty()) {
            binding.tilPassword.error = "Ingresá tu contraseña"
            isValid = false
        } else if (password.length < 6) {
            // Regla básica: mínimo 6 caracteres (para la tesis puedo mencionar que se puede endurecer)
            binding.tilPassword.error = "Mínimo 6 caracteres"
            isValid = false
        } else binding.tilPassword.error = null

        return isValid
    }

    /**
     * Me suscribo a los LiveData del ViewModel:
     *  - loginResult → éxito o error
     *  - isLoading   → mostrar/ocultar progress bar
     */
    private fun observeViewModel() {
        viewModel.loginResult.observe(this) { result ->
            result.fold(
                onSuccess = {
                    // Login correcto: doy la bienvenida y navego al Home
                    Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                },
                onFailure = { error ->
                    val message = error.message ?: "Error al iniciar sesión"

                    // Si el mensaje indica que falta verificación de email, muestro un diálogo específico
                    if (message.contains("verificar", ignoreCase = true) ||
                        message.contains("verificación", ignoreCase = true)) {
                        mostrarDialogoVerificacion(message)
                    } else {
                        // Cualquier otro error lo muestro en un Toast
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                }
            )
        }

        // Control del estado de carga
        viewModel.isLoading.observe(this) { isLoading ->
            binding.btnLogin.isEnabled = !isLoading
            binding.progressBar.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }
    }

    /**
     * Diálogo para el caso en que el usuario todavía no verificó su email.
     * Ofrezco dos opciones:
     *  - Cerrar el diálogo
     *  - Reenviar el email de verificación
     */
    private fun mostrarDialogoVerificacion(mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle("📧 Verificá tu email")
            .setMessage("$mensaje\n\n¿No recibiste el correo? Revisá la carpeta de spam o solicitá uno nuevo.")
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .setNeutralButton("Reenviar email") { dialog, _ ->
                dialog.dismiss()
                reenviarEmailVerificacion()
            }
            .setCancelable(true)
            .show()
    }

    /**
     * Lógica para reenviar el email de verificación.
     * Acá llamo directamente a un endpoint específico usando Volley.
     */
    private fun reenviarEmailVerificacion() {
        val email = binding.etDniOrEmail.text.toString().trim()

        // Para reenviar verificación necesito que el identificador sea un email válido
        if (email.isEmpty() || !email.contains("@")) {
            Toast.makeText(this, "Ingresá tu email para reenviar la verificación", Toast.LENGTH_SHORT).show()
            return
        }

        // Muestro loading mientras hago la llamada
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        // Endpoint dedicado a reenviar el correo de verificación
        val url = "https://medisoft.com.ar/medisoft_api/api/medisoft_api/reenviar_verificacion.php"

        // Armo el body en formato JSON
        val jsonBody = org.json.JSONObject().apply {
            put("email", email)
        }

        // Request con JsonObjectRequest de Volley
        val request = com.android.volley.toolbox.JsonObjectRequest(
            com.android.volley.Request.Method.POST,
            url,
            jsonBody,
            { response ->
                // Respuesta OK del servidor
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true

                val message = response.optString("message", "Email enviado")
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            },
            { _ ->
                // Aunque falle, por seguridad no revelo si el email existe o no
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true

                Toast.makeText(
                    this,
                    "Si el email existe, te enviaremos un nuevo link de verificación.",
                    Toast.LENGTH_LONG
                ).show()
            }
        )

        // Encolo la request en Volley
        com.android.volley.toolbox.Volley.newRequestQueue(this).add(request)
    }

    /**
     * Navego a la pantalla principal (MainActivity) limpiando el back stack.
     */
    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    /**
     * Aplico una animación de "latido" al logo para darle dinamismo a la pantalla.
     */
    private fun startLogoPulseAnimation() {
        val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.logo_pulse)
        pulseAnim.repeatMode = Animation.RESTART
        pulseAnim.repeatCount = Animation.INFINITE
        binding.ivLogo.startAnimation(pulseAnim)
    }

    /**
     * Alterna el idioma de la app entre español (es) e inglés (en).
     * Luego recreo la Activity para aplicar los cambios.
     */
    private fun toggleLanguage() {
        val currentLang = resources.configuration.locales[0].language
        val newLang = if (currentLang == "es") "en" else "es"
        applyLocale(newLang)
        recreate()
    }

    /**
     * Aplica el locale seleccionado a la configuración actual de la app.
     */
    private fun applyLocale(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = resources.configuration
        config.setLocale(locale)

        @Suppress("DEPRECATION")
        baseContext.resources.updateConfiguration(
            config,
            baseContext.resources.displayMetrics
        )
    }

    /**
     * Actualiza el texto del botón de idioma:
     *  - Si la app está en español → muestro "EN"
     *  - Si está en inglés → muestro "ES"
     */
    private fun updateLanguageButtonLabel() {
        val currentLang = resources.configuration.locales[0].language
        val label = if (currentLang == "es") "EN" else "ES"
        binding.btnChangeLanguage.text = label
    }
}
