package com.example.medisoftmobile.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.medisoftmobile.db.entity.PagoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Dao de pagos.
 *
 * Desde esta interfaz defino todas las operaciones que hago sobre la tabla
 * local "pagos" que uso como cache offline del historial.
 */
@Dao
interface PagoDao {

    /**
     * Obtengo todos los pagos ordenados del más reciente al más antiguo.
     *
     * Devuelvo un Flow porque así puedo observar los cambios en tiempo real
     * desde la capa de presentación (ViewModel/UI).
     */
    @Query("SELECT * FROM pagos ORDER BY fecha_pago DESC")
    fun getAllPagos(): Flow<List<PagoEntity>>

    /**
     * Inserto o actualizo una lista de pagos en la base de datos local.
     *
     * Si un pago ya existe con el mismo id, lo reemplazo (estrategia REPLACE)
     * para mantener el historial sincronizado con la API.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPagos(pagos: List<PagoEntity>)

    /**
     * Borro todos los registros de la tabla de pagos.
     *
     * Lo uso cuando necesito refrescar completamente el cache
     * desde el backend.
     */
    @Query("DELETE FROM pagos")
    suspend fun deleteAllPagos()
}
