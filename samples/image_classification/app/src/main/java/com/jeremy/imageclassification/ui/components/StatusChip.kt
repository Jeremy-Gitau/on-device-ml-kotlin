package com.jeremy.imageclassification.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StatusChip(
    inferenceMs: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .background(Color(0xCC17191D), RoundedCornerShape(50))
                .semantics {
                    contentDescription = "On device, CPU, $inferenceMs milliseconds"
                }.padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(
            text = "On device · CPU · $inferenceMs ms",
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}
