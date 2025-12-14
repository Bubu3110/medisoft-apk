package com.example.medisoftmobile.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.ColorInt

/**
 * Utilizo esta clase para obtener fácilmente los colores según
 * si el usuario tiene tema claro u oscuro.
 *
 * Está pensada para Activities y Fragments tradicionales
 * (no uso Compose en este proyecto).
 */
object ThemeUtils {

    /**
     * Devuelve true si el sistema está en modo oscuro.
     */
    fun isDarkTheme(context: Context): Boolean {
        val uiMode = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
        return uiMode == Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Color primario actual.
     */
    @ColorInt
    fun getPrimaryColor(context: Context): Int {
        return if (isDarkTheme(context)) {
            DarkColors.Primary
        } else {
            LightColors.Primary
        }
    }

    /**
     * Color de fondo principal.
     */
    @ColorInt
    fun getBackgroundColor(context: Context): Int {
        return if (isDarkTheme(context)) {
            DarkColors.Background
        } else {
            LightColors.Background
        }
    }

    /**
     * Color de superficie (tarjetas, paneles, etc.).
     */
    @ColorInt
    fun getSurfaceColor(context: Context): Int {
        return if (isDarkTheme(context)) {
            DarkColors.Surface
        } else {
            LightColors.Surface
        }
    }

    /**
     * Color para estados de error.
     */
    @ColorInt
    fun getErrorColor(context: Context): Int {
        return if (isDarkTheme(context)) {
            DarkColors.Error
        } else {
            LightColors.Error
        }
    }
}
