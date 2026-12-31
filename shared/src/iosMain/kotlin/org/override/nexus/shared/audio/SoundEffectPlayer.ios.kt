package org.override.nexus.shared.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSData
import platform.Foundation.create

@OptIn(ExperimentalForeignApi::class)
private class IosSoundEffectPlayer : SoundEffectPlayer {
    private val players: Map<GameSound, AVAudioPlayer?> =
        GameSound.entries.associateWith { sound ->
            val wav = ToneSynthesizer.toWavBytes(ToneSynthesizer.synthesizePcm(sound))
            val data = wav.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = wav.size.toULong())
            }
            AVAudioPlayer(data = data, error = null).also { it.prepareToPlay() }
        }

    override fun play(sound: GameSound) {
        val player = players[sound] ?: return
        player.currentTime = 0.0
        player.play()
    }

    override fun release() {
        players.values.forEach { it?.stop() }
    }
}

@Composable
actual fun rememberSoundEffectPlayer(): SoundEffectPlayer {
    val player = remember { IosSoundEffectPlayer() }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}
