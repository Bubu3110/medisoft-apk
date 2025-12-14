package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.medisoftmobile.R
import com.example.medisoftmobile.databinding.ActivitySplashBinding
import com.example.medisoftmobile.utils.SessionManager

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflo el layout del splash usando ViewBinding
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Refuerzo la inicialización del SessionManager
        // Acá me aseguro de que el SessionManager tenga el context de la app
        SessionManager.init(applicationContext)

        // FORZAR LIMPIEZA DE SESIÓN (temporal para testing)
        // Mientras estoy desarrollando, limpio siempre la sesión para que
        // el splash me mande al login y pueda probar el flujo desde cero.
        SessionManager.clear()

        // DEBUG: Ver qué hay en SessionManager
        // Estos logs los uso para confirmar qué valores tiene la sesión
        // cuando arranca la app (token, usuario_id, estado de login, etc.).
        val token = SessionManager.getToken()
        val userId = SessionManager.getUserId()
        Log.d("SPLASH_DEBUG", "Token: $token")
        Log.d("SPLASH_DEBUG", "UserId: $userId")
        Log.d("SPLASH_DEBUG", "IsLoggedIn: ${SessionManager.isLoggedIn()}")

        // Arranco las animaciones del logo y el texto MEDISOFT
        // La idea es que, mientras se “prepara” la app, se vea el branding.
        startSplashAnimations()

        // Si ya tengo sesión activa voy directo al Home, si no al Login
        // Acá defino a qué Activity voy a navegar después del splash:
        //  - Si el usuario está logueado → MainActivity (Home)
        //  - Si no tiene sesión → LoginActivity
        val destino = if (SessionManager.isLoggedIn()) {
            Log.d("SPLASH_DEBUG", "Navegando a MainActivity")
            MainActivity::class.java
        } else {
            Log.d("SPLASH_DEBUG", "Navegando a LoginActivity")
            LoginActivity::class.java
        }

        // Dejo el splash visible ~1 segundo y luego navego
        // Uso un Handler con un pequeño delay para que se vea la animación
        // y después reemplazo la pantalla por la Activity de destino.
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, destino).apply {
                // Con estos flags limpio la pila de Activities para que el
                // usuario no pueda volver al splash con el botón “Atrás”.
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            // Cierro el Splash para que no quede en el back stack
            finish()
        }, 1200L)
    }

    /**
     * Arranco las animaciones del logo y del título "Medisoft"
     * para que la pantalla de splash se vea más profesional.
     */
    private fun startSplashAnimations() {
        // Animación del logo (zoom + fade)
        val logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_zoom_fade)
        // Animación del título (fade + desplazamiento hacia arriba)
        val titleAnim = AnimationUtils.loadAnimation(this, R.anim.title_fade_up)

        // Aplico las animaciones a las vistas del layout
        binding.ivLogoSplash.startAnimation(logoAnim)
        binding.tvSplashTitle.startAnimation(titleAnim)
    }
}
