package org.override.nexus.shared

import org.override.nexus.shared.audio.GameSound
import org.override.nexus.shared.audio.ToneSynthesizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ToneSynthesizerTest {
    @Test
    fun synthesizesValidWavForEveryGameSound() {
        for (sound in GameSound.entries) {
            val pcm = ToneSynthesizer.synthesizePcm(sound)
            assertTrue(pcm.isNotEmpty(), "PCM should not be empty for $sound")

            val wav = ToneSynthesizer.toWavBytes(pcm)
            assertEquals(44 + pcm.size * 2, wav.size)
            assertEquals("RIFF", wav.copyOfRange(0, 4).decodeToString())
            assertEquals("WAVE", wav.copyOfRange(8, 12).decodeToString())
        }
    }
}
