package org.override.nexus.games.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.levels.Ala1Levels
import org.override.nexus.games.levels.Ala2Levels
import org.override.nexus.games.levels.Ala3Levels
import org.override.nexus.games.levels.Ala4Levels
import org.override.nexus.games.levels.LevelCatalog
import org.override.nexus.games.render.GamePalette
import org.override.nexus.shared.storage.rememberProgressStore

private data class WingSection(
    val title: String,
    val subtitle: String,
    val rooms: List<LevelDef>,
)

/**
 * Selector de alas y salas con progreso persistido para las 15 pruebas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LevelSelectScreen(
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val progressStore = rememberProgressStore()
    val completedIds = remember { progressStore.loadCompletedRoomIds() }
    val totalRooms = LevelCatalog.all.size
    val completedCount = LevelCatalog.all.count { it.id in completedIds }

    val wings = listOf(
        WingSection("Ala 1 · El Almacén", "Asignación de variables", Ala1Levels.rooms),
        WingSection("Ala 2 · Los Pasillos Oscuros", "Compuertas binarias y memoria", Ala2Levels.rooms),
        WingSection("Ala 3 · El Salón de las Balanzas", "Comparaciones relacionales", Ala3Levels.rooms),
        WingSection("Ala 4 · La Torre del Corazón", "Reglas combinadas", Ala4Levels.rooms),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GamePalette.Background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Selecciona una sala",
                    color = GamePalette.WireOn,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "$completedCount / $totalRooms completadas",
                    color = if (completedCount == totalRooms) GamePalette.DoorOpenGlow else Color(0xFF94A3B8),
                    fontSize = 13.sp,
                )
            }
            TextButton(onClick = onBack) {
                Text("Volver", color = Color(0xFFE2E8F0))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { if (totalRooms > 0) completedCount.toFloat() / totalRooms else 0f },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = GamePalette.DoorOpenGlow,
            trackColor = GamePalette.RoomWall,
        )

        Spacer(modifier = Modifier.height(16.dp))

        wings.forEach { wing ->
            Text(
                text = wing.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = wing.subtitle,
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                wing.rooms.forEach { room ->
                    val globalIndex = LevelCatalog.all.indexOfFirst { it.id == room.id }
                    RoomChip(
                        badge = room.ruleBadge,
                        roomNumber = globalIndex + 1,
                        completed = room.id in completedIds,
                        onClick = { if (globalIndex >= 0) onSelectLevel(globalIndex) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun RoomChip(
    badge: String,
    roomNumber: Int,
    completed: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = if (completed) GamePalette.DoorOpenGlow else GamePalette.StoneTop
    val bgColor = if (completed) Color(0xFF122C29) else GamePalette.RoomWall

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bgColor)
            .border(1.5.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (completed) "$badge ✓" else badge,
                color = if (completed) GamePalette.DoorOpenGlow else GamePalette.WireOn,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Sala $roomNumber",
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp,
            )
        }
    }
}
