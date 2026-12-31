package org.override.nexus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import org.override.nexus.games.levels.LevelCatalog
import org.override.nexus.games.presentation.GameScreen
import org.override.nexus.games.presentation.LevelSelectScreen
import org.override.nexus.shared.storage.rememberProgressStore

@Serializable
private data object HomeRoute : NavKey

@Serializable
private data object LevelSelectRoute : NavKey

@Serializable
private data class GameRoute(val levelIndex: Int = 0) : NavKey

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF111622)) {
            val backStack = remember { mutableStateListOf<NavKey>(HomeRoute) }

            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<HomeRoute> {
                        val progressStore = rememberProgressStore()
                        val completedIds = remember { progressStore.loadCompletedRoomIds() }
                        val firstIncomplete = remember(completedIds) {
                            LevelCatalog.all.indexOfFirst { it.id !in completedIds }.takeIf { it >= 0 } ?: 0
                        }
                        HomeScreen(
                            completedCount = LevelCatalog.all.count { it.id in completedIds },
                            totalCount = LevelCatalog.all.size,
                            onPlay = { backStack.add(GameRoute(levelIndex = firstIncomplete)) },
                            onSelectLevel = { backStack.add(LevelSelectRoute) },
                        )
                    }
                    entry<LevelSelectRoute> {
                        LevelSelectScreen(
                            onSelectLevel = { index -> backStack.add(GameRoute(levelIndex = index)) },
                            onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        )
                    }
                    entry<GameRoute> { route ->
                        GameScreen(
                            initialLevelIndex = route.levelIndex,
                            onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun HomeScreen(
    completedCount: Int,
    totalCount: Int,
    onPlay: () -> Unit,
    onSelectLevel: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111622))
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Override Nexus",
                color = Color(0xFFFBBF24),
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (completedCount > 0) {
                    "Progreso: $completedCount / $totalCount salas completadas"
                } else {
                    "Aprende lógica jugando · 4 alas · $totalCount salas"
                },
                color = if (completedCount == totalCount && totalCount > 0) Color(0xFF34D399) else Color(0xFFCBD5E1),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                ) {
                    Text(
                        text = if (completedCount in 1 until totalCount) "Continuar" else "Jugar",
                        color = Color(0xFF0F172A),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                }
                OutlinedButton(onClick = onSelectLevel) {
                    Text(
                        text = "Salas",
                        color = Color(0xFFE2E8F0),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
