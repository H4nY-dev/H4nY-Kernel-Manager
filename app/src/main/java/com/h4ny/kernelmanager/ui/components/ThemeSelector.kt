package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYShapes
import com.h4ny.kernelmanager.data.model.ThemeMode

private data class ThemeOption(
    val mode: ThemeMode,
    val title: String,
    val description: String,
    val previewColor: Color,
    val previewAccent: Color
)

private val themeOptions = listOf(
    ThemeOption(
        ThemeMode.PURE_BLACK,
        "Pure Black Theme",
        "True black - Default",
        Color(0xFF000000),
        Color(0xFF00D9FF)
    ),
    ThemeOption(
        ThemeMode.DARK,
        "Dark Theme",
        "Comfortable dark appearance",
        Color(0xFF242424),
        Color(0xFF00D9FF)
    ),
    ThemeOption(
        ThemeMode.WHITE,
        "White Theme",
        "Clean and bright appearance",
        Color(0xFFFFFFFF),
        Color(0xFF00758A)
    ),
    ThemeOption(
        ThemeMode.SYSTEM,
        "System default",
        "Follow Android system settings",
        Color(0xFF777777),
        Color(0xFFFFFFFF)
    )
)

@Composable
fun ThemeSelector(
    selectedMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        themeOptions.forEach { option ->
            val selected = selectedMode == option.mode
            val shape = RoundedCornerShape(14.dp)

            val borderColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(
                    alpha = 0.4f
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        MaterialTheme.colorScheme.surface
                    )
                    .border(H4nYDimensions.BorderWidth, borderColor, shape)
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = {
                            onModeSelected(option.mode)
                        }
                    )
                    .padding(H4nYDimensions.SpacingSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(H4nYDimensions.SpacingSmall)
            ) {
                ThemePreview(
                    background = option.previewColor,
                    accent = option.previewAccent
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(H4nYDimensions.SpacingXXSmall))

                    Text(
                        text = option.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                RadioButton(
                    selected = selected,
                    enabled = enabled,
                    onClick = null
                )
            }
        }
    }
}

@Composable
private fun ThemePreview(
    background: Color,
    accent: Color
) {
    val shape = H4nYShapes.Small

    Column(
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(background)
            .border(H4nYDimensions.BorderWidth, Color.Gray, shape)
            .padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(4.dp)
                .background(Color.Gray)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(4.dp)
                .background(Color.Gray)
        )
    }
}
