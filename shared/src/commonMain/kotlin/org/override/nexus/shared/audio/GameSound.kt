package org.override.nexus.shared.audio

/**
 * Efectos de sonido cortos del juego sintetizados en tiempo real (100% offline).
 */
enum class GameSound {
    JUMP,
    LEVER_ON,
    LEVER_OFF,
    PLATE,
    SLOT,
    DOOR_OPEN,
    LEVEL_COMPLETE,
    FELL_OUT,
}

/** Puerto multiplataforma para reproducir [GameSound] sin acoplar el motor al audio nativo. */
interface SoundEffectPlayer {
    fun play(sound: GameSound)
    fun release() {}
}
