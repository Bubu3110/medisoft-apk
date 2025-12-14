package com.example.medisoftmobile

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * Test instrumental básico generado por Android Studio.
 *
 * Este tipo de prueba se ejecuta directamente en un dispositivo físico
 * o en un emulador, permitiendo validar componentes que requieren
 * interacción real con Android (contextos, recursos, servicios, etc.).
 *
 * Lo mantengo como test mínimo para comprobar que el contexto de la app
 * se carga correctamente y que el packageName coincide con el declarado
 * en el AndroidManifest y en build.gradle.
 *
 * En mi caso, esta prueba sirve como verificación inicial de que la app
 * puede iniciarse en un entorno real de Android sin errores de configuración.
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContext() {
        // Obtengo el contexto real de la app en ejecución.
        // Esto me permite acceder a recursos, configuración y metadata de la app.
        val appContext = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        // Valido que el packageName sea el esperado para esta app.
        // Si el nombre no coincide, significa que hubo un error en la configuración
        // del proyecto o en el manifiesto.
        assertEquals("com.example.medisoftmobile", appContext.packageName)
    }
}
