package org.override.nexus

import androidx.compose.ui.window.ComposeUIViewController
import org.override.nexus.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = { initKoin() }
) {
    App()
}
