package com.jeremy.imageclassification.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun ShutterBar(
    onCapture: () -> Unit,
    onPickImage: () -> Unit,
    modifier: Modifier = Modifier,
    captureEnabled: Boolean = true,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(54.dp)
                    .background(Color(0xCC20242A), CircleShape)
                    .clickable(onClick = onPickImage, role = Role.Button)
                    .semantics { contentDescription = "Choose a photo from gallery" },
            contentAlignment = Alignment.Center,
        ) {
            Text("▧", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        }
        Box(
            modifier =
                Modifier
                    .size(78.dp)
                    .background(Color.White.copy(alpha = if (captureEnabled) 0.96f else 0.4f), CircleShape)
                    .clickable(enabled = captureEnabled, onClick = onCapture, role = Role.Button)
                    .semantics { contentDescription = "Take a photo" },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(66.dp)
                        .background(Color.Transparent, CircleShape)
                        .semantics { contentDescription = "Camera shutter" },
            )
        }
    }
}
