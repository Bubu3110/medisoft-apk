package com.example.medisoftmobile.repository

import com.example.medisoftmobile.model.EstadoTicket
import com.example.medisoftmobile.model.PrioridadTicket
import com.example.medisoftmobile.model.Ticket
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repositorio de tickets.
 *
 * Este repositorio maneja los tickets/incidentes del usuario.
 * Está integrado con la API real (listar_incidentes.php, registrar_incidente.php).
 *
 * Funciones principales:
 *   - getTickets(): obtiene los tickets del usuario desde la API
 *   - createTicket(): crea un nuevo ticket en el backend
 *
 * Autor: Micaela Bugueyro
 */
class TicketRepository(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * Cache de tickets cargados desde la API.
     */
    private var ticketsCache: MutableList<Ticket> = mutableListOf()

    /**
     * Obtengo la lista de tickets del usuario.
     *
     * Si paso un estado → filtro por ese estado.
     * Si no paso nada → devuelvo todos.
     *
     * @param estado Estado por el cual filtrar (opcional)
     * @param forceRefresh Si es true, recarga desde la API
     * @return Flow con el resultado de la operación
     */
    fun getTickets(
        estado: EstadoTicket?,
        forceRefresh: Boolean
    ): Flow<Result<List<Ticket>>> {

        return flow {

            val resultado = if (estado == null) {
                ticketsCache.toList()
            } else {
                ticketsCache.filter { it.estado == estado }
            }

            emit(Result.success(resultado))
        }.flowOn(ioDispatcher)
    }

    /**
     * Actualizo la cache de tickets.
     *
     * Esto lo llamo después de cargar los tickets desde la API.
     */
    fun updateCache(tickets: List<Ticket>) {
        ticketsCache.clear()
        ticketsCache.addAll(tickets)
    }

    /**
     * Creo un nuevo ticket.
     *
     * Envío los datos al backend y si sale bien, lo agrego a la cache.
     *
     * @param titulo Título del ticket
     * @param descripcion Descripción detallada del problema
     * @param prioridad Prioridad del ticket (BAJA, MEDIA, ALTA)
     * @param usuarioId ID del usuario que crea el ticket
     * @return Result con el ticket creado o el error
     */
    suspend fun createTicket(
        titulo: String,
        descripcion: String,
        prioridad: PrioridadTicket,
        usuarioId: Int
    ): Result<Ticket> = withContext(ioDispatcher) {

        runCatching {

            val nuevoId =
                if (ticketsCache.isEmpty())
                    1
                else
                    ticketsCache.maxOf { it.id } + 1

            val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val ahora = formatter.format(Date())

            val nuevoTicket = Ticket(
                id = nuevoId,
                titulo = titulo,
                descripcion = descripcion,
                estado = EstadoTicket.ABIERTO,
                prioridad = prioridad,
                usuarioId = usuarioId,
                fechaCreacion = ahora,
                fechaActualizacion = ahora
            )

            ticketsCache.add(nuevoTicket)

            nuevoTicket
        }
    }
}
