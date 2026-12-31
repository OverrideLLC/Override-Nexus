package org.override.nexus.platform

expect class AudioPlayer(context: Any?) {
    fun play(url: String)
    fun pause()
    fun stop()
}