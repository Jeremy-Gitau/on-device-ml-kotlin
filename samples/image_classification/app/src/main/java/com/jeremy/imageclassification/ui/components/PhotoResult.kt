package com.jeremy.imageclassification.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jeremy.imageclassification.domain.models.PredictionDomain
import com.jeremy.imageclassification.ui.viewmodel.ClassifierAction

@Composable
fun PhotoResult(
    photo: Bitmap,
    isLoading: Boolean,
    predictions: List<PredictionDomain>,
    error: String?,
    onAction: (ClassifierAction) -> Unit,
    onPickAnother: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            bitmap = photo.asImageBitmap(),
            contentDescription = "Selected photo cropped to the square region classified by the model",
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(26.dp)),
        )
        PredictionCard(
            isLoading = isLoading,
            predictions = predictions,
            error = error,
            isPaused = false,
            onTogglePaused = {},
            isPhotoMode = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { onAction(ClassifierAction.ClearPhoto) },
                modifier =
                    Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Retake photo" },
            ) {
                Text("Retake", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onPickAnother,
                modifier =
                    Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Pick another photo" },
            ) {
                Text("Pick another", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
