package org.override.nexus.shared.storage

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private class AndroidProgressStore(context: Context) : ProgressStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadCompletedRoomIds(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()

    override fun markCompleted(roomId: String): Set<String> {
        val updated = loadCompletedRoomIds() + roomId
        prefs.edit().putStringSet(KEY_COMPLETED, updated).apply()
        return updated
    }

    override fun clear() {
        prefs.edit().remove(KEY_COMPLETED).apply()
    }

    companion object {
        private const val PREFS_NAME = "override_nexus_progress"
        private const val KEY_COMPLETED = "completed_rooms"
    }
}

@Composable
actual fun rememberProgressStore(): ProgressStore {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidProgressStore(context) }
}
