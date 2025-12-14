package com.example.medisoftmobile

import android.app.Application
import com.example.medisoftmobile.db.MedisoftDatabase
import com.example.medisoftmobile.network.ApiService
import com.example.medisoftmobile.network.RetrofitClient
import com.example.medisoftmobile.repository.AuthRepository
import com.example.medisoftmobile.repository.FacturaRepository
import com.example.medisoftmobile.repository.PagoRepository
import com.example.medisoftmobile.repository.TicketRepository
import com.example.medisoftmobile.utils.SessionManager

/**
 * Esta es la clase Application de mi app Medisoft Mobile.
 * Se ejecuta antes que cualquier Activity y la uso para
 * inicializar todo lo global del proyecto.
 *
 * La idea es centralizar acá:
 *  - Inicialización de SessionManager
 *  - Creación de la base de datos Room
 *  - Configuración de Retrofit
 *  - Creación de los repositorios principales (auth, facturas, pagos, tickets)
 */
class MedisoftApplication : Application() {

    companion object {
        /**
         * Guardo una referencia estática a la instancia de la app
         * para poder acceder al contexto y a los repositorios
         * desde otras partes del código cuando lo necesito.
         *
         * De esta forma, si en algún momento una Activity o un ViewModel
         * necesita el AuthRepository, puedo acceder con:
         *   (application as MedisoftApplication).authRepository
         */
        lateinit var instance: MedisoftApplication
            private set
    }

    /** Instancia única de la base de datos Room. */
    lateinit var database: MedisoftDatabase
        private set

    /** Cliente principal de Retrofit con todas las APIs configuradas. */
    lateinit var apiService: ApiService
        private set

    /** Repositorio de autenticación (login, registro, sesión). */
    lateinit var authRepository: AuthRepository
        private set

    /**
     * Repositorio de facturas.
     * Por ahora trabaja con datos mock para la demo de la tesis,
     * pero lo dejo preparado para conectarlo a la API real más adelante.
     */
    lateinit var facturaRepository: FacturaRepository
        private set

    /** Repositorio de pagos, que combina API + Room (estrategia offline-first). */
    lateinit var pagoRepository: PagoRepository
        private set

    /**
     * Repositorio de tickets/soporte.
     * En esta primera versión también lo manejo como mock,
     * pero la estructura ya queda lista para conectarlo al backend.
     */
    lateinit var ticketRepository: TicketRepository
        private set

    /**
     * Punto de entrada principal de la aplicación.
     * Este método se ejecuta una sola vez cuando se levanta la app.
     *
     * Acá inicializo:
     *  - SessionManager
     *  - Base de datos Room
     *  - Cliente Retrofit
     *  - Repositorios que después usan los ViewModels
     */
    override fun onCreate() {
        super.onCreate()
        // Guardo la instancia de la aplicación para poder reutilizarla
        // en otras partes del proyecto.
        instance = this

        // Inicializo el manejador de sesión (SharedPreferences).
        // A partir de acá, SessionManager ya puede guardar/leer datos del cliente.
        SessionManager.init(this)

        // Inicializo la base de datos Room en modo singleton.
        // De esta forma siempre uso la misma instancia de MedisoftDatabase.
        database = MedisoftDatabase.getDatabase(this)

        // Inicializo Retrofit con mi BASE_URL definida en Constants.
        // RetrofitClient.instance ya viene configurado con logs, timeouts, etc.
        apiService = RetrofitClient.instance

        // Creo los repositorios que después inyecto en los ViewModels.
        // AuthRepository se encarga de login, registro y manejo de sesión.
        authRepository = AuthRepository(apiService)

        // Facturas (mock por ahora, pero respetando la misma interfaz
        // que después tendrá cuando esté conectado al backend real).
        facturaRepository = FacturaRepository()

        // Pagos → conecto la API y el DAO local de pagos.
        // Este repositorio implementa el enfoque offline-first:
        //  - Trae datos desde la API
        //  - Los guarda en Room
        //  - Y la app lee siempre desde la base local.
        pagoRepository = PagoRepository(
            apiService = apiService,
            pagoDao = database.pagoDao()
        )

        // Tickets (soporte) – también mock por ahora.
        // Más adelante lo voy a reemplazar por un repositorio conectado a la API.
        ticketRepository = TicketRepository()
    }
}
