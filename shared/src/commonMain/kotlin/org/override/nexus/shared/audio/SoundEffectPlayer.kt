package org.override.nexus.shared.audio

import androidx.compose.runtime.Composable

/** Provee un [SoundEffectPlayer] ligado al ciclo de vida del Composable actual. */
@Composable
expect fun rememberSoundEffectPlayer(): SoundEffectPlayer
