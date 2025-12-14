package com.example.medisoftmobile.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.medisoftmobile.databinding.FragmentHomeBinding
import com.example.medisoftmobile.ui.AyudaActivity
import com.example.medisoftmobile.ui.ChatbotActivity
import com.example.medisoftmobile.ui.FacturasActivity
import com.example.medisoftmobile.ui.HistorialPagosActivity
import com.example.medisoftmobile.ui.IncidentesActivity
import com.example.medisoftmobile.ui.LogoutActivity
import com.example.medisoftmobile.ui.PerfilActivity
import com.example.medisoftmobile.utils.SessionManager

/**
 * Fragment de inicio (Home) de Medisoft.
 *
 * Desde este tablero el afiliado puede acceder a:
 *  - Perfil
 *  - Facturas
 *  - Pagos
 *  - Incidentes
 *  - Chatbot
 *  - Ayuda
 *  - Cerrar sesión
 *
 * Lo estructuro como un menú principal de accesos rápidos a todas
 * las funcionalidades centrales de la app.
 */
class HomeFragment : Fragment() {

    // ViewBinding para manejar la vista de forma segura
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflo el layout del fragment usando ViewBinding
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Apenas la vista está lista, configuro todos los botones del dashboard
     * y la lógica del botón de cerrar sesión.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDashboard()
        setupLogoutButton()
    }

    // ----------------------------------------------------------
    // DASHBOARD (Botones principales)
    // ----------------------------------------------------------
    private fun setupDashboard() {

        // Va al perfil del usuario
        binding.btnPerfil.setOnClickListener {
            startActivity(Intent(requireContext(), PerfilActivity::class.java))
        }

        // Abre la pantalla de facturas
        binding.btnFacturas.setOnClickListener {
            startActivity(Intent(requireContext(), FacturasActivity::class.java))
        }

        // Abre el historial de pagos
        binding.btnPagos.setOnClickListener {
            startActivity(Intent(requireContext(), HistorialPagosActivity::class.java))
        }

        // Muestra el formulario para crear un nuevo incidente
        binding.btnIncidentes.setOnClickListener {
            startActivity(Intent(requireContext(), IncidentesActivity::class.java))
        }

        // Acceso al chatbot automático
        binding.btnChatbot.setOnClickListener {
            startActivity(Intent(requireContext(), ChatbotActivity::class.java))
        }

        // Acceso a la sección de ayuda (carrusel + FAQ)
        binding.btnAyuda.setOnClickListener {
            startActivity(Intent(requireContext(), AyudaActivity::class.java))
        }
    }

    // ----------------------------------------------------------
    // BOTÓN DE CERRAR SESIÓN (Home)
    // ----------------------------------------------------------
    private fun setupLogoutButton() {
        // Listener compartido para el botón y el texto
        val logoutClickListener = View.OnClickListener {
            logout()
        }

        // Icono de cerrar sesión en el header
        binding.btnCerrarSesion.setOnClickListener(logoutClickListener)

        // Texto debajo del icono
        binding.tvCerrarSesionMensaje.setOnClickListener(logoutClickListener)
    }

    // ----------------------------------------------------------
    // ACCIÓN FINAL DE LOGOUT
    // ----------------------------------------------------------
    private fun logout() {
        // Limpio todos los datos guardados del usuario en SessionManager
        SessionManager.clear()

        // Voy a LogoutActivity que muestra el logo de salida
        val intent = Intent(requireContext(), LogoutActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)

        // Cierro la Activity que contiene este fragment
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Evito fugas de memoria anulando el binding
        _binding = null
    }
}
