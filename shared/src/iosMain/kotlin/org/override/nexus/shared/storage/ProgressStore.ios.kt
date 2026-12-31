package org.override.nexus.shared.storage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private class IosProgressStore : ProgressStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadCompletedRoomIds(): Set<String> {
        val list = defaults.arrayForKey(KEY_COMPLETED) ?: return emptySet()
        return list.mapNotNull { it as? String }.toSet()
    }

    override fun markCompleted(roomId: String): Set<String> {
        val updated = loadCompletedRoomIds() + roomId
        defaults.setObject(updated.toList(), forKey = KEY_COMPLETED)
        return updated
    }

    override fun clear() {
        defaults.removeObjectForKey(KEY_COMPLETED)
    }

    companion object {
        private const val KEY_COMPLETED = "override_nexus_completed_rooms"
    }
}

@Composable
actual fun rememberProgressStore(): ProgressStore = remember { IosProgressStore() }
