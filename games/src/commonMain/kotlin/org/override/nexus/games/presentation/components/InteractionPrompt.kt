package org.override.nexus.games.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Etiqueta flotante contextual que aparece cuando el jugador puede activar una palanca.
 */
@Composable
internal fun InteractionPrompt(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .safeDrawingPadding()
            .padding(bottom = 86.dp)
            .background(Color(0xDD0F172A), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = Color(0xFFFBBF24),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
