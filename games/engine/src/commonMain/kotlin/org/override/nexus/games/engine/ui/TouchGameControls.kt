package org.override.nexus.games.engine.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Controles multitáctiles en pantalla (`←`, `→`, `Usar`, `Saltar`).
 *
 * Usa `awaitPointerEventScope` en lugar de `Button(onClick)` para que el usuario
 * pueda mantener dirección y pulsar salto de forma simultánea.
 */
@Composable
fun TouchGameControls(
    onLeftChanged: (Boolean) -> Unit,
    onRightChanged: (Boolean) -> Unit,
    onJumpChanged: (Boolean) -> Unit,
    onInteractPressed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TouchControlButton(
                label = "←",
                width = 64.dp,
                accentColor = Color(0xFF38BDF8),
                onPressedChange = onLeftChanged,
            )
            TouchControlButton(
                label = "→",
                width = 64.dp,
                accentColor = Color(0xFF38BDF8),
                onPressedChange = onRightChanged,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TouchControlButton(
                label = "Usar",
                width = 76.dp,
                accentColor = Color(0xFFFBBF24),
                onPressedChange = { pressed ->
                    if (pressed) onInteractPressed()
                },
            )
            TouchControlButton(
                label = "Saltar",
                width = 80.dp,
                accentColor = Color(0xFF34D399),
                onPressedChange = onJumpChanged,
            )
        }
    }
}

@Composable
private fun TouchControlButton(
    label: String,
    width: Dp,
    accentColor: Color,
    onPressedChange: (Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (pressed) accentColor.copy(alpha = 0.45f) else Color(0xAA0F172A)
    val borderColor = if (pressed) accentColor else Color(0x6694A3B8)

    Box(
        modifier = Modifier
            .size(width = width, height = 56.dp)
            .clip(shape)
            .background(bgColor)
            .border(width = 1.5.dp, color = borderColor, shape = shape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyDown = event.changes.any { it.pressed }
                        if (anyDown != pressed) {
                            pressed = anyDown
                            onPressedChange(anyDown)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
