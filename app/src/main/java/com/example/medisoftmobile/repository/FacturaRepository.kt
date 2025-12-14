package com.example.medisoftmobile.repository

import com.example.medisoftmobile.model.Factura
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Repositorio de facturas.
 *
 * Este repositorio maneja la obtención de facturas del usuario.
 * Las facturas vienen de la API real (facturas.php) y se muestran
 * en FacturasActivity.
 *
 * Funciones principales:
 *   - getFacturas(): obtiene las facturas del usuario desde la API
 *   - getFacturaById(): busca una factura específica
 *   - downloadFacturaPdf(): descarga el PDF de una factura
 *
 *
 */
class FacturaRepository(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * Lista de facturas cargadas desde la API.
     * Se actualiza cada vez que llamo a getFacturas().
     */
    private var facturasCache: List<Factura> = emptyList()

    /**
     * Devuelvo la lista de facturas del usuario.
     *
     * Las facturas se cargan desde FacturasActivity usando Volley,
     * pero mantengo este método por si necesito usarlo desde otro lugar.
     *
     * Uso Result para mantener el mismo estándar que en los demás
     * repositorios del proyecto.
     */
    suspend fun getFacturas(): Result<List<Factura>> = withContext(ioDispatcher) {
        Result.success(facturasCache)
    }

    /**
     * Actualizo la cache de facturas.
     *
     * Esto lo llamo desde FacturasActivity después de cargar
     * las facturas desde la API.
     */
    fun updateCache(facturas: List<Factura>) {
        facturasCache = facturas
    }

    /**
     * Obtengo una factura por ID dentro de la cache.
     *
     * Si no existe, devuelvo un Result.failure con una excepción clara.
     */
    suspend fun getFacturaById(id: Int): Result<Factura> = withContext(ioDispatcher) {
        val factura = facturasCache.find { it.id == id }
        if (factura != null) {
            Result.success(factura)
        } else {
            Result.failure(NoSuchElementException("Factura no encontrada"))
        }
    }

    /**
     * Descarga el PDF asociado a una factura consultando la URL almacenada en pdfUrl.
     *
     * Este método me permite abrir, guardar o compartir el PDF de la factura
     * directamente desde la app.
     *
     * Devuelvo Result<ByteArray> para que la UI pueda decidir qué hacer con el PDF.
     */
    suspend fun downloadFacturaPdf(facturaId: Int): Result<ByteArray> =
        withContext(ioDispatcher) {

            // Primero busco la factura en la cache
            val facturaResult = getFacturaById(facturaId)

            // Manejo ambos casos con fold
            facturaResult.fold(
                onSuccess = { factura ->

                    // Si la factura no tiene PDF, no continúo
                    val url = factura.pdfUrl
                        ?: return@withContext Result.failure(
                            IllegalStateException("La factura no tiene PDF asociado")
                        )

                    try {
                        // Abro conexión HTTP a la URL del PDF
                        val connection = URL(url).openConnection() as HttpURLConnection
                        connection.connect()

                        return@fold if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                            // Leo todos los bytes del PDF
                            val bytes = connection.inputStream.use { it.readBytes() }
                            Result.success(bytes)
                        } else {
                            Result.failure(
                                IOException("Error HTTP ${connection.responseCode} al descargar el PDF")
                            )
                        }
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )
        }
}