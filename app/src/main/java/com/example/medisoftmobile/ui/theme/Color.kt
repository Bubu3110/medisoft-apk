package com.example.medisoftmobile.ui.theme

import androidx.annotation.ColorInt

/**
 * En este archivo centralizo la paleta de colores de Medisoft Mobile.
 *
 * Todos los colores están definidos como Int con anotación @ColorInt,
 * para poder usarlos sin problemas en Views tradicionales (sin Compose).
 *
 * Uso la notación ARGB: 0xAARRGGBB, y los convierto explícitamente a Int
 * con .toInt() para evitar que el compilador los infiera como Long.
 */

/* =====================  TEMA CLARO  ===================== */

object LightColors {

    /** Color principal institucional (verde). */
    @ColorInt val Primary: Int = 0xFF006C4C.toInt()
    @ColorInt val OnPrimary: Int = 0xFFFFFFFF.toInt()
    @ColorInt val PrimaryContainer: Int = 0xFF8EF8D0.toInt()
    @ColorInt val OnPrimaryContainer: Int = 0xFF002114.toInt()

    /** Color secundario para elementos complementarios. */
    @ColorInt val Secondary: Int = 0xFF4D6357.toInt()
    @ColorInt val OnSecondary: Int = 0xFFFFFFFF.toInt()
    @ColorInt val SecondaryContainer: Int = 0xFFCFE9DB.toInt()
    @ColorInt val OnSecondaryContainer: Int = 0xFF082018.toInt()

    /** Color terciario (azulado) para acciones específicas. */
    @ColorInt val Tertiary: Int = 0xFF3D6373.toInt()
    @ColorInt val OnTertiary: Int = 0xFFFFFFFF.toInt()
    @ColorInt val TertiaryContainer: Int = 0xFFC1E8FB.toInt()
    @ColorInt val OnTertiaryContainer: Int = 0xFF001F29.toInt()

    /** Colores de error. */
    @ColorInt val Error: Int = 0xFFBA1A1A.toInt()
    @ColorInt val OnError: Int = 0xFFFFFFFF.toInt()
    @ColorInt val ErrorContainer: Int = 0xFFFFDAD6.toInt()
    @ColorInt val OnErrorContainer: Int = 0xFF410002.toInt()

    /** Fondos y superficies. */
    @ColorInt val Background: Int = 0xFFFFFBFE.toInt()
    @ColorInt val OnBackground: Int = 0xFF1C1B1F.toInt()
    @ColorInt val Surface: Int = 0xFFFFFBFE.toInt()
    @ColorInt val OnSurface: Int = 0xFF1C1B1F.toInt()
    @ColorInt val SurfaceVariant: Int = 0xFFDAE5DD.toInt()
    @ColorInt val OnSurfaceVariant: Int = 0xFF3F4944.toInt()
}

/* =====================  TEMA OSCURO  ===================== */

object DarkColors {

    /** Color principal adaptado al modo oscuro. */
    @ColorInt val Primary: Int = 0xFF71DBB4.toInt()
    @ColorInt val OnPrimary: Int = 0xFF003826.toInt()
    @ColorInt val PrimaryContainer: Int = 0xFF005139.toInt()
    @ColorInt val OnPrimaryContainer: Int = 0xFF8EF8D0.toInt()

    /** Secundarios. */
    @ColorInt val Secondary: Int = 0xFFB3CCC0.toInt()
    @ColorInt val OnSecondary: Int = 0xFF1E352B.toInt()
    @ColorInt val SecondaryContainer: Int = 0xFF344C41.toInt()
    @ColorInt val OnSecondaryContainer: Int = 0xFFCFE9DB.toInt()

    /** Terciarios. */
    @ColorInt val Tertiary: Int = 0xFFA5CCE7.toInt()
    @ColorInt val OnTertiary: Int = 0xFF073543.toInt()
    @ColorInt val TertiaryContainer: Int = 0xFF244C5A.toInt()
    @ColorInt val OnTertiaryContainer: Int = 0xFFC1E8FB.toInt()

    /** Errores. */
    @ColorInt val Error: Int = 0xFFFFB4AB.toInt()
    @ColorInt val OnError: Int = 0xFF690005.toInt()
    @ColorInt val ErrorContainer: Int = 0xFF93000A.toInt()
    @ColorInt val OnErrorContainer: Int = 0xFFFFDAD6.toInt()

    /** Fondos y superficies. */
    @ColorInt val Background: Int = 0xFF1C1B1F.toInt()
    @ColorInt val OnBackground: Int = 0xFFE6E1E5.toInt()
    @ColorInt val Surface: Int = 0xFF1C1B1F.toInt()
    @ColorInt val OnSurface: Int = 0xFFE6E1E5.toInt()
    @ColorInt val SurfaceVariant: Int = 0xFF3F4944.toInt()
    @ColorInt val OnSurfaceVariant: Int = 0xFFBEC9C2.toInt()
}
