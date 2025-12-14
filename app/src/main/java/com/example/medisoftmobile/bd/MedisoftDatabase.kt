package com.example.medisoftmobile.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.medisoftmobile.db.entity.PagoEntity

/**
 * Base de datos local de la app.
 *
 * Acá guardo sólo la tabla de pagos porque la uso como almacenamiento
 * offline (para tener historial disponible sin conexión).
 *
 * Si más adelante quiero agregar más tablas, simplemente las incluyo en "entities".
 */
@Database(
    entities = [PagoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MedisoftDatabase : RoomDatabase() {

    // Dao que uso para acceder a la tabla de pagos
    abstract fun pagoDao(): PagoDao

    companion object {

        @Volatile
        private var INSTANCE: MedisoftDatabase? = null

        /**
         * Devuelve una única instancia de la base de datos (patrón Singleton).
         *
         * Uso applicationContext para asegurar que no se filtre memoria.
         * Además habilito "fallbackToDestructiveMigration" para evitar errores
         * si cambio la versión mientras estoy desarrollando.
         */
        fun getDatabase(context: Context): MedisoftDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedisoftDatabase::class.java,
                    "medisoft_db"
                )
                    // Si cambio versión en desarrollo, Room recrea la BD automáticamente.
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
