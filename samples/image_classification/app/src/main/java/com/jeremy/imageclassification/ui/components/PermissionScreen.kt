package com.jeremy.imageclassification.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class CameraPermissionState {
    NOT_YET_ASKED,
    GRANTED,
    DENIED,
    PERMANENTLY_DENIED,
}

@Composable
fun PermissionScreen(
    state: CameraPermissionState,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Camera access",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text =
                when (state) {
                    CameraPermissionState.DENIED ->
                        "Allow camera access to classify what you see."
                    CameraPermissionState.PERMANENTLY_DENIED ->
                        "Camera access is off. Turn it on in app settings to continue."
                    else -> "Use your camera to identify objects on your device."
                },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        when (state) {
            CameraPermissionState.PERMANENTLY_DENIED -> {
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.widthIn(min = 180.dp),
                ) {
                    Text("Open app settings")
                }
            }

            CameraPermissionState.NOT_YET_ASKED,
            CameraPermissionState.DENIED,
            -> {
                OutlinedButton(
                    onClick = onRequestPermission,
                    modifier = Modifier.widthIn(min = 180.dp),
                ) {
                    Text("Allow camera")
                }
            }

            CameraPermissionState.GRANTED -> Unit
        }
    }
}
