package com.example.medisoftmobile.repository

import com.example.medisoftmobile.db.PagoDao
import com.example.medisoftmobile.db.entity.PagoEntity
import com.example.medisoftmobile.model.ApiResponse
import com.example.medisoftmobile.model.Pago
import com.example.medisoftmobile.network.ApiService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/**
 * Repositorio de pagos con estrategia offline-first.
 *
 * En este repositorio centralizo todo el manejo de pagos combinando:
 *  - API remota (backend PHP + MySQL)
 *  - Base de datos local (Room, tabla pagos)
 *
 * La idea es tomar como fuente de verdad la base local (Room)
 * y usar la API solamente para sincronizar cuando hace falta.
 *
 * Esto permite que el usuario pueda ver su historial de pagos
 * incluso si en ese momento no tiene conexión.
 */
class PagoRepository(
    private val apiService: ApiService,
    private val pagoDao: PagoDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * Devuelvo un Flow con la lista de pagos del usuario.
     *
     * Parâmetros:
     *  @param usuarioId     ID del usuario logueado.
     *  @param forceRefresh  Si es true, primero intento sincronizar con la API.
     *
     * Comportamiento:
     *  1) Si forceRefresh = true → llamo al backend y actualizo la tabla local.
     *  2) Siempre emito lo que tenga en Room como fuente principal.
     *
     * Esto encaja con la idea de "offline-first": priorizo lo local,
     * pero tengo la posibilidad de refrescar contra el servidor.
     */
    fun getPagos(
        usuarioId: Int,
        forceRefresh: Boolean
    ): Flow<Result<List<Pago>>> {

        return flow {

            // 1) Si me piden refrescar, intento traer pagos del backend
            if (forceRefresh) {
                val remoteResult = withContext(ioDispatcher) {
                    // runCatching captura cualquier excepción y la envuelve en Result
                    runCatching { refreshPagosFromRemote(usuarioId) }
                }

                // Si la sincronización remota falla, emito el error
                // pero igualmente sigo mostrando lo que tenga localmente.
                remoteResult.exceptionOrNull()?.let { e ->
                    emit(Result.failure<List<Pago>>(e))
                }
            }

            // 2) Siempre emito los datos locales como fuente principal
            val localFlow: Flow<Result<List<Pago>>> = pagoDao.getAllPagos()
                // Convierto la lista de PagoEntity a la lista de Pago (modelo de dominio)
                .map { list -> list.map { it.toDomain() } }
                // Empaqueto la lista en un Result.success para la capa de UI
                .map { pagos -> Result.success(pagos) }

            emitAll(localFlow)
        }.flowOn(ioDispatcher)  // Fuerzo a que todo este flujo corra en el dispatcher de IO
    }

    /**
     * Llamo a la API y actualizo la tabla local de pagos.
     *
     * Mi endpoint devuelve:
     *   ApiResponse<List<Pago>>
     * por lo tanto, la lista de pagos viene directamente en body.data.
     *
     * Flujo:
     *  1) Hago la request a getPagos(usuarioId).
     *  2) Valido que la respuesta HTTP haya sido exitosa.
     *  3) Valido que el body no sea nulo y que tenga datos.
     *  4) Convierto la lista de Pago a PagoEntity.
     *  5) Limpio la tabla local y guardo los datos más recientes.
     */
    private suspend fun refreshPagosFromRemote(usuarioId: Int) {
        val response = apiService.getPagos(usuarioId)

        // Si la respuesta HTTP no está en el rango 200-299, lanzo HttpException
        if (!response.isSuccessful) {
            throw HttpException(response)
        }

        // Me alineo con ApiService: ApiResponse<List<Pago>>
        val body: ApiResponse<List<Pago>> =
            response.body() ?: throw IOException("Respuesta vacía del servidor")

        val pagosRemotos: List<Pago> = body.data
            ?: throw IOException("La respuesta no contiene datos de pagos")

        // Convierto cada Pago del backend a PagoEntity para Room
        val entities: List<PagoEntity> = pagosRemotos.map { it.toEntity() }

        // Estrategia simple: borro todo y guardo el historial actualizado
        pagoDao.deleteAllPagos()
        pagoDao.insertPagos(entities)
    }
}

/**
 * Extensión para transformar PagoEntity (modelo de base de datos local)
 * a Pago (modelo de dominio que usa el resto de la app).
 *
 * En la base local no tengo algunos campos que sí maneja el backend:
 *  - fecha_aprobacion
 *  - factura_numero
 *  - factura_total
 *  - factura_vencimiento
 *
 * Por eso, en esta conversión los dejo en null.
 */
private fun PagoEntity.toDomain(): Pago =
    Pago(
        id = id,
        factura_id = factura_id,
        usuario_id = usuario_id,
        monto_pagado = monto_pagado,
        metodo_pago = metodo_pago,
        fecha_pago = fecha_pago,
        comprobante_path = comprobante_path,
        referencia_externa = referencia_externa,
        estado = estado,
        fecha_aprobacion = null,
        factura_numero = null,
        factura_total = null,
        factura_vencimiento = null
    )

/**
 * Extensión para transformar Pago (modelo que viene de la API)
 * a PagoEntity (modelo de base de datos local para Room).
 *
 * Sólo persisto los campos que realmente existen en la tabla `pagos`.
 * Campos como created_at y updated_at los dejo con el valor por defecto (null).
 */
private fun Pago.toEntity(): PagoEntity =
    PagoEntity(
        id = id,
        usuario_id = usuario_id,
        factura_id = factura_id,
        monto_pagado = monto_pagado,
        metodo_pago = metodo_pago,
        fecha_pago = fecha_pago,
        comprobante_path = comprobante_path,
        estado = estado,
        referencia_externa = referencia_externa
        // created_at y updated_at usan el valor por defecto = null
    )
