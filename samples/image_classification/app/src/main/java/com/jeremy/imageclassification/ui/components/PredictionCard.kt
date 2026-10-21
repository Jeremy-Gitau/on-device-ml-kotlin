package com.jeremy.imageclassification.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeremy.imageclassification.domain.models.PredictionDomain
import com.jeremy.imageclassification.ui.theme.ImageClassificationTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PredictionCard(
    isLoading: Boolean,
    predictions: List<PredictionDomain>,
    error: String?,
    isPaused: Boolean,
    onTogglePaused: () -> Unit,
    modifier: Modifier = Modifier,
    isPhotoMode: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Color(0xF2181B20),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isPhotoMode) "PHOTO ANALYSIS" else "LIVE ANALYSIS",
                    color = Color(0xFFACB3BD),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
                if (!isPhotoMode) {
                    IconButton(
                        onClick = onTogglePaused,
                        modifier =
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2B3038))
                                .semantics {
                                    contentDescription =
                                        if (isPaused) {
                                            "Resume live classification"
                                        } else {
                                            "Pause live classification"
                                        }
                                },
                    ) {
                        Text(
                            text = if (isPaused) "▶" else "Ⅱ",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            when {
                isLoading -> LoadingContent()
                error != null -> ErrorContent(error)
                predictions.isNotEmpty() -> PredictionContent(predictions, isPhotoMode)
                isPaused ->
                    Text(
                        text = "Live classification paused",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                else ->
                    Text(
                        text = "Center an object in the frame",
                        color = Color(0xFFD0D4DA),
                        style = MaterialTheme.typography.bodyLarge,
                    )
            }
        }
    }
}

@Composable
private fun PredictionContent(
    predictions: List<PredictionDomain>,
    isPhotoMode: Boolean,
) {
    val top = predictions.first()
    val lowConfidence = top.confidence < 0.30f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text =
                if (lowConfidence) {
                    if (isPhotoMode) "Not sure what this is" else "Not sure, try moving closer"
                } else {
                    formatLabel(top.label)
                },
            modifier = Modifier.weight(1f, fill = false),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "${(top.confidence * 100).roundToInt()}%",
            modifier = Modifier.padding(start = 12.dp, bottom = 4.dp),
            color = Color(0xFF9EE6C3),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
    ConfidenceBar(top.confidence, Modifier.padding(top = 14.dp, bottom = 16.dp))

    predictions.drop(1).take(2).forEachIndexed { index, prediction ->
        PredictionRow(prediction, index == 1)
    }
}

@Composable
private fun PredictionRow(
    prediction: PredictionDomain,
    isLast: Boolean,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = if (isLast) 0.dp else 13.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatLabel(prediction.label),
                modifier = Modifier.weight(1f),
                color = Color(0xFFE1E4E8),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "${(prediction.confidence * 100).roundToInt()}%",
                modifier = Modifier.padding(start = 12.dp),
                color = Color(0xFFB4BBC4),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        ConfidenceBar(prediction.confidence, Modifier.padding(top = 7.dp))
    }
}

@Composable
private fun ConfidenceBar(
    confidence: Float,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = confidence.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "confidence",
    )
    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(5.dp)
                .semantics {
                    contentDescription = "Confidence ${(confidence * 100).roundToInt()} percent"
                },
    ) {
        val radius = size.height / 2
        drawRoundRect(
            color = Color(0xFF353B44),
            cornerRadius = CornerRadius(radius),
        )
        drawRoundRect(
            color = Color(0xFF8DDEB6),
            size = size.copy(width = size.width * animatedProgress),
            cornerRadius = CornerRadius(radius),
        )
    }
}

@Composable
private fun LoadingContent() {
    val transition = rememberInfiniteTransition(label = "loading")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(850),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "loading pulse",
    )
    Text(
        text = "Loading model…",
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(13.dp))
    Spacer(
        Modifier
            .fillMaxWidth(0.72f)
            .height(14.dp)
            .alpha(alpha)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF414852)),
    )
    Spacer(Modifier.height(10.dp))
    Spacer(
        Modifier
            .fillMaxWidth(0.94f)
            .height(7.dp)
            .alpha(alpha)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF343A43)),
    )
}

@Composable
private fun ErrorContent(message: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(
            modifier =
                Modifier
                    .size(36.dp)
                    .semantics { contentDescription = "Classification error" },
        ) {
            drawCircle(color = Color(0xFF5A3737), style = Stroke(width = 2.dp.toPx()))
            drawLine(
                color = Color(0xFFFFB4AB),
                start = Offset(size.width / 2, size.height * 0.25f),
                end = Offset(size.width / 2, size.height * 0.58f),
                strokeWidth = 2.dp.toPx(),
            )
            drawCircle(
                color = Color(0xFFFFB4AB),
                radius = 1.5.dp.toPx(),
                center = Offset(size.width / 2, size.height * 0.75f),
            )
        }
        Text(
            text = message,
            modifier = Modifier.padding(start = 14.dp),
            color = Color(0xFFFFDAD6),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

private fun formatLabel(label: String): String =
    label.replace('_', ' ').replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
    }

private val previewPredictions =
    listOf(
        PredictionDomain("golden_retriever", 0.92f),
        PredictionDomain("Labrador_retriever", 0.06f),
        PredictionDomain("tennis_ball", 0.02f),
    )

@Preview(showBackground = true, backgroundColor = 0xFF090B0E)
@Composable
private fun PredictionCardLoadingPreview() {
    ImageClassificationTheme {
        PredictionCard(true, emptyList(), null, false, {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF090B0E)
@Composable
private fun PredictionCardSuccessPreview() {
    ImageClassificationTheme {
        PredictionCard(false, previewPredictions, null, false, {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF090B0E)
@Composable
private fun PredictionCardLowConfidencePreview() {
    ImageClassificationTheme {
        PredictionCard(
            false,
            listOf(
                PredictionDomain("tabby_cat", 0.24f),
                PredictionDomain("tiger_cat", 0.19f),
                PredictionDomain("Egyptian_cat", 0.11f),
            ),
            null,
            false,
            {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF090B0E)
@Composable
private fun PredictionCardErrorPreview() {
    ImageClassificationTheme {
        PredictionCard(false, emptyList(), "Unable to classify this frame.", false, {})
    }
}
