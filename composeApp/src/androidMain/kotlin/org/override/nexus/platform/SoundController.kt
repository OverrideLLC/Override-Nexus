package org.override.nexus.platform

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

actual class AudioPlayer actual constructor(context: Any?) {
    private val context: Context = context as Context
    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(this.context).build()

    actual fun play(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    actual fun pause() {
        exoPlayer.pause()
    }

    actual fun stop() {
        exoPlayer.stop()
    }
}