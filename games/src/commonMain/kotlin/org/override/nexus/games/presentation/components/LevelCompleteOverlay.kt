package org.override.nexus.games.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Superposición mostrada al cruzar la puerta abierta de una sala.
 */
@Composable
internal fun LevelCompleteOverlay(
    ruleBadge: String,
    totalLevels: Int,
    allCompleted: Boolean,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA020617)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .background(Color(0xFF1E293B), RoundedCornerShape(20.dp))
                .padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (allCompleted) {
                    "¡Completaste las $totalLevels salas!"
                } else {
                    "¡Puerta abierta! ($ruleBadge)"
                },
                color = Color(0xFFFBBF24),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
            ) {
                Text(
                    text = if (allCompleted) "Volver a jugar" else "Siguiente sala",
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
