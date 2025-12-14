package com.example.medisoftmobile.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.medisoftmobile.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Servicio de Firebase Cloud Messaging que utilizo para manejar
 * todas las notificaciones push que recibe la app.
 *
 * Acá proceso:
 *  - Notificaciones visibles (title/body)
 *  - Notificaciones solo con payload de datos
 *  - Renovación del token FCM
 *
 * También agregué el chequeo de permisos para Android 13+,
 * y definí correctamente el canal de notificaciones.
 */
class MedisoftFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "Notificación recibida de: ${remoteMessage.from}")

        // Procesar payload de datos
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Payload de datos: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        }

        // Procesar notificación visible
        remoteMessage.notification?.let { notification ->
            val title = notification.title ?: DEFAULT_NOTIFICATION_TITLE
            val body = notification.body ?: ""
            showNotification(title, body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo token FCM generado: $token")

        // Cuando tenga endpoint backend lo envío desde acá
        sendRegistrationToServer(token)
    }

    /**
     * Manejo centralizado de notificaciones basadas en `type`.
     * Esto me permite unificar la lógica por categoría.
     */
    private fun handleDataMessage(data: Map<String, String>) {
        when (data[DATA_KEY_TYPE]) {

            TYPE_VENCIMIENTO -> showNotification(
                "Vencimiento de factura",
                data["mensaje"] ?: "Tenés una factura próxima a vencer."
            )

            TYPE_PAGO_CONFIRMADO -> showNotification(
                "Pago confirmado",
                data["mensaje"] ?: "Tu pago fue registrado correctamente."
            )

            TYPE_SOPORTE_RESPUESTA -> showNotification(
                "Respuesta de soporte",
                data["mensaje"] ?: "Tenés una nueva respuesta del área de soporte."
            )

            else -> {
                Log.w(TAG, "Tipo de notificación desconocido")
                data["mensaje"]?.let { showNotification(DEFAULT_NOTIFICATION_TITLE, it) }
            }
        }
    }

    /**
     * Encargado de mostrar una notificación.
     * Hago el chequeo de permisos para Android 13 en adelante.
     */
    private fun showNotification(title: String, body: String) {

        // Android 13+: requiere permiso manual
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                Log.w(TAG, "Sin permiso POST_NOTIFICATIONS → no muestro notificación")
                return
            }
        }

        createNotificationChannelIfNeeded()

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_home)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
    }

    /**
     * Crear canal de notificaciones (obligatorio desde Android 8).
     */
    private fun createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    /**
     * Envío del token FCM al backend.
     * Lo dejo preparado para integrar cuando la API esté lista.
     */
    private fun sendRegistrationToServer(token: String) {
        // TODO: Implementar cuando agregues endpoint en Laravel.
        Log.d(TAG, "Token listo para enviar al backend: $token")
    }

    companion object {

        private const val TAG = "MedisoftFCMService"

        // Identificadores del canal
        private const val CHANNEL_ID = "medisoft_notifications"
        private const val CHANNEL_NAME = "Notificaciones Medisoft"
        private const val CHANNEL_DESCRIPTION = "Notificaciones generales de la app Medisoft"
        private const val NOTIFICATION_ID = 1001

        // Tipo de notificaciones del backend
        private const val DATA_KEY_TYPE = "type"
        private const val TYPE_VENCIMIENTO = "vencimiento"
        private const val TYPE_PAGO_CONFIRMADO = "pago_confirmado"
        private const val TYPE_SOPORTE_RESPUESTA = "soporte_respuesta"

        private const val DEFAULT_NOTIFICATION_TITLE = "Medisoft"
    }
}
