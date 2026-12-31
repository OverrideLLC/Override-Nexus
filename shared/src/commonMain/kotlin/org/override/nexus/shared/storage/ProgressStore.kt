package org.override.nexus.shared.storage

import androidx.compose.runtime.Composable

/**
 * Almacén ligero multiplataforma para persistir qué salas completó el jugador.
 */
interface ProgressStore {
    /** Devuelve el conjunto de IDs de salas completadas. */
    fun loadCompletedRoomIds(): Set<String>

    /** Marca la sala [roomId] como completada y devuelve el conjunto actualizado. */
    fun markCompleted(roomId: String): Set<String>

    /** Borra todo el progreso guardado. */
    fun clear()
}

/** Provee una instancia de [ProgressStore] respaldada por la plataforma actual. */
@Composable
expect fun rememberProgressStore(): ProgressStore
