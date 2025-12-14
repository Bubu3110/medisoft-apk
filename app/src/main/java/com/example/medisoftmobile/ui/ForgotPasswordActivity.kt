package com.example.medisoftmobile.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.medisoftmobile.databinding.ActivityForgotPasswordBinding

/**
 * Pantalla de "Olvidaste tu contraseña".
 *
 * Acá le pido al usuario el email con el que está registrado
 * para poder iniciar el flujo de recuperación de contraseña.
 *
 * Por ahora simulo el envío con un Toast; más adelante puedo
 * conectar esta pantalla con el endpoint real de la API.
 */
class ForgotPasswordActivity : AppCompatActivity() {

    // ViewBinding para acceder a las vistas de forma segura
    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflo el layout usando ViewBinding
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuro la lógica de la pantalla
        setupUI()
    }

    /**
     * Configuro toda la lógica de la pantalla:
     *  - Botón de "Enviar instrucciones"
     *  - Link para volver al login
     */
    private fun setupUI() {

        // Cuando el usuario toca "Enviar instrucciones" valido el email
        binding.btnSendInstructions.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()

            // Validación básica: campo vacío
            if (email.isEmpty()) {
                binding.tilEmail.error = "Ingresá tu email registrado"

                // Validación de formato usando patrón estándar de Android
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Email inválido"

            } else {
                // Si pasa las validaciones, limpio el error
                binding.tilEmail.error = null

                // Muestro un loader mientras simulo la operación
                binding.progressBar.visibility = View.VISIBLE
                binding.btnSendInstructions.isEnabled = false

                // Por ahora simulo el envío con un pequeño delay
                // (en el futuro acá iría la llamada real a la API)
                binding.root.postDelayed({
                    binding.progressBar.visibility = View.GONE
                    binding.btnSendInstructions.isEnabled = true

                    // Mensaje neutral de seguridad: no indica si el mail existe o no
                    Toast.makeText(
                        this,
                        "Si el email existe en el sistema, te voy a enviar un correo con las instrucciones.",
                        Toast.LENGTH_LONG
                    ).show()

                    // Cierro la pantalla y vuelvo al login
                    finish()
                }, 1500)
            }
        }

        // Desde este texto vuelvo al login sin hacer nada extra
        binding.tvBackToLogin.setOnClickListener {
            finish()
        }
    }
}

