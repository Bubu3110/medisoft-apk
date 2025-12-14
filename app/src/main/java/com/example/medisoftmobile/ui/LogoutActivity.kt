package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.medisoftmobile.R
import com.example.medisoftmobile.databinding.ActivityLogoutBinding

/**
 * Pantalla de cierre de sesión.
 *
 * La uso como transición luego de limpiar la sesión:
 * - Muestro el logo animado (mismo efecto de pulso que el login).
 * - Desde la flecha del toolbar, el usuario vuelve al login.
 *
 * Mantengo esta pantalla separada para no dejar al usuario
 * “en negro” mientras se destruye la sesión.
 */
class LogoutActivity : AppCompatActivity() {

    // ViewBinding para acceder a las vistas del layout de forma segura
    private lateinit var binding: ActivityLogoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflo el layout asociado a esta pantalla
        binding = ActivityLogoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicio la animación del logo
        setupLogoAnimation()
        // Configuro la navegación de la flecha del toolbar
        setupNavigation()
    }

    /**
     * Inicio la animación del logo para darle efecto visual de transición.
     * Uso la misma animación de pulso que en la pantalla de Login.
     */
    private fun setupLogoAnimation() {
        val anim = AnimationUtils.loadAnimation(this, R.anim.logo_pulse)
        binding.ivLogoLogout.startAnimation(anim)
    }

    /**
     * Acción de la flecha del toolbar:
     * Vuelve directamente al Login, limpiando toda la pila de actividades
     * para que el usuario no pueda volver atrás después de cerrar sesión.
     */
    private fun setupNavigation() {
        binding.toolbarLogout.setNavigationOnClickListener {
            startActivity(
                Intent(this, LoginActivity::class.java).apply {
                    // FLAG_ACTIVITY_CLEAR_TASK: limpia la pila de actividades
                    // FLAG_ACTIVITY_NEW_TASK: inicia una nueva tarea con LoginActivity
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
            // Cierro esta Activity para completar la transición
            finish()
        }
    }
}
