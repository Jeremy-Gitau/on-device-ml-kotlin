package com.jeremy.imageclassification.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jeremy.imageclassification.ui.viewmodel.ClassifierAction
import com.jeremy.imageclassification.ui.viewmodel.ClassifierMode

@Composable
fun ModeSwitch(
    mode: ClassifierMode,
    onAction: (ClassifierAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .background(Color(0xCC17191D), RoundedCornerShape(50))
                .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ClassifierMode.entries.forEach { option ->
            val selected = mode == option
            Text(
                text = if (option == ClassifierMode.LIVE) "Live" else "Photo",
                modifier =
                    Modifier
                        .weight(1f)
                        .background(
                            if (selected) Color(0xFF414951) else Color.Transparent,
                            RoundedCornerShape(50),
                        ).semantics { this.selected = selected }
                        .selectable(
                            selected = selected,
                            onClick = { onAction(ClassifierAction.SetMode(option)) },
                            role = Role.RadioButton,
                        ).padding(horizontal = 20.dp, vertical = 10.dp),
                color = if (selected) Color.White else Color(0xFFBEC4CC),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
