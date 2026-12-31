package org.override.nexus.shared.audio

import kotlin.math.PI
import kotlin.math.sin

/**
 * Generador puro en Kotlin de efectos PCM 16-bit mono (22 050 Hz) con envolvente suave.
 * Permite audio nítido e instantáneo sin depender de archivos externos.
 */
object ToneSynthesizer {
    const val SAMPLE_RATE = 22_050

    /** Devuelve muestras PCM 16-bit para el efecto indicado. */
    fun synthesizePcm(sound: GameSound): ShortArray = when (sound) {
        GameSound.JUMP -> sweep(startHz = 280f, endHz = 560f, durationMs = 110, volume = 0.22f)
        GameSound.LEVER_ON -> sequence(
            note(440f, 55, 0.20f),
            note(660f, 70, 0.20f),
        )
        GameSound.LEVER_OFF -> sequence(
            note(520f, 50, 0.18f),
            note(330f, 70, 0.18f),
        )
        GameSound.PLATE -> note(587f, 80, 0.18f)
        GameSound.SLOT -> sequence(
            note(523f, 65, 0.20f),
            note(659f, 90, 0.20f),
        )
        GameSound.DOOR_OPEN -> sequence(
            note(392f, 80, 0.22f),
            note(494f, 80, 0.22f),
            note(587f, 120, 0.22f),
        )
        GameSound.LEVEL_COMPLETE -> sequence(
            note(523f, 90, 0.24f),
            note(659f, 90, 0.24f),
            note(784f, 90, 0.24f),
            note(1046f, 220, 0.25f),
        )
        GameSound.FELL_OUT -> sweep(startHz = 320f, endHz = 140f, durationMs = 200, volume = 0.22f)
    }

    /** Empaqueta muestras PCM 16-bit en un buffer WAV estándar (útil en iOS `AVAudioPlayer`). */
    fun toWavBytes(samples: ShortArray): ByteArray {
        val dataSize = samples.size * 2
        val wav = ByteArray(44 + dataSize)

        // Cabecera RIFF/WAVE PCM mono 16-bit
        writeAscii(wav, 0, "RIFF")
        writeIntLE(wav, 4, 36 + dataSize)
        writeAscii(wav, 8, "WAVE")
        writeAscii(wav, 12, "fmt ")
        writeIntLE(wav, 16, 16)
        writeShortLE(wav, 20, 1) // PCM
        writeShortLE(wav, 22, 1) // Mono
        writeIntLE(wav, 24, SAMPLE_RATE)
        writeIntLE(wav, 28, SAMPLE_RATE * 2)
        writeShortLE(wav, 32, 2)
        writeShortLE(wav, 34, 16)
        writeAscii(wav, 36, "data")
        writeIntLE(wav, 40, dataSize)

        var offset = 44
        for (s in samples) {
            wav[offset++] = (s.toInt() and 0xFF).toByte()
            wav[offset++] = ((s.toInt() shr 8) and 0xFF).toByte()
        }
        return wav
    }

    private fun note(freqHz: Float, durationMs: Int, volume: Float): ShortArray =
        sweep(freqHz, freqHz, durationMs, volume)

    private fun sweep(startHz: Float, endHz: Float, durationMs: Int, volume: Float): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            // Envolvente suave de ataque (10%) y decaimiento (90%) para evitar clics.
            val envelope = when {
                t < 0.1f -> t / 0.1f
                else -> (1f - t) / 0.9f
            }
            val sample = (sin(phase) * volume * envelope).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun sequence(vararg parts: ShortArray): ShortArray {
        val total = parts.sumOf { it.size }
        val out = ShortArray(total)
        var cursor = 0
        for (part in parts) {
            part.copyInto(out, cursor)
            cursor += part.size
        }
        return out
    }

    private fun writeAscii(dst: ByteArray, offset: Int, text: String) {
        text.forEachIndexed { i, c -> dst[offset + i] = c.code.toByte() }
    }

    private fun writeIntLE(dst: ByteArray, offset: Int, value: Int) {
        dst[offset] = (value and 0xFF).toByte()
        dst[offset + 1] = ((value shr 8) and 0xFF).toByte()
        dst[offset + 2] = ((value shr 16) and 0xFF).toByte()
        dst[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(dst: ByteArray, offset: Int, value: Int) {
        dst[offset] = (value and 0xFF).toByte()
        dst[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }
}
