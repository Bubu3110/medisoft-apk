package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.medisoftmobile.R
import com.example.medisoftmobile.databinding.ActivityMainBinding
import com.example.medisoftmobile.utils.SessionManager

/**
 * MainActivity
 *
 * Esta actividad es la pantalla principal de la app una vez que el usuario inicia sesión.
 * Acá no tengo lógica compleja porque la responsabilidad principal es cargar el layout
 * y dejar preparado el contenedor donde se va a mostrar el HomeFragment.
 *
 * Mantengo esta Activity lo más simple posible porque toda la navegación central
 * se gestiona desde el fragmento de inicio.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding  // Binding del layout principal

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflo el layout usando ViewBinding para acceder a sus vistas sin findViewById
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Por ahora no tengo lógica adicional acá porque todo el contenido visible
        // (botones de perfil, facturas, pagos, etc.) lo manejo desde el HomeFragment.
        //
        // Esta Activity funciona como contenedor base al que vuelvo después del login.
    }
}
