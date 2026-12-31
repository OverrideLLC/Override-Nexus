package org.override.nexus.shared.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

private class AndroidSoundEffectPlayer : SoundEffectPlayer {
    private val pcmCache: Map<GameSound, ShortArray> =
        GameSound.entries.associateWith { ToneSynthesizer.synthesizePcm(it) }

    override fun play(sound: GameSound) {
        val samples = pcmCache[sound] ?: return
        runCatching {
            val bytesSize = samples.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(ToneSynthesizer.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(bytesSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.setNotificationMarkerPosition(samples.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack?) {
                    t?.release()
                }
                override fun onPeriodicNotification(t: AudioTrack?) = Unit
            })
            track.play()
        }
    }
}

@Composable
actual fun rememberSoundEffectPlayer(): SoundEffectPlayer {
    val player = remember { AndroidSoundEffectPlayer() }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}
