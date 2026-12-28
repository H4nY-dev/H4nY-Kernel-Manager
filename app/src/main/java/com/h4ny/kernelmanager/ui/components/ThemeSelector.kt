package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import com.h4ny.kernelmanager.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.data.model.ThemeMode
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYShapes

private data class ThemeOption(
    val mode: ThemeMode,
    val titleRes: Int,
    val descriptionRes: Int,
    val background: Color,
    val surface: Color,
    val accent: Color
)

private val themeOptions = listOf(
    ThemeOption(
        ThemeMode.PURE_BLACK,
        R.string.theme_pure_black,
        R.string.theme_pure_black_description,
        Color(0xFF000000),
        Color(0xFF101010),
        Color(0xFF00D9FF)
    ),
    ThemeOption(
        ThemeMode.DARK,
        R.string.theme_dark,
        R.string.theme_dark_description,
        Color(0xFF121212),
        Color(0xFF242424),
        Color(0xFF00D9FF)
    ),
    ThemeOption(
        ThemeMode.WHITE,
        R.string.theme_white,
        R.string.theme_white_description,
        Color(0xFFFFFFFF),
        Color(0xFFF2F4F6),
        Color(0xFF00758A)
    ),
    ThemeOption(
        ThemeMode.SYSTEM,
        R.string.theme_system,
        R.string.theme_system_description,
        Color(0xFF242424),
        Color(0xFF404040),
        Color(0xFF00D9FF)
    )
)

@Composable
fun ThemeSelector(
    selectedMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
    ) {
        val singleColumn =
            maxWidth < 280.dp || fontScale > 1.3f

        Column(
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingSmall
            )
        ) {
            if (singleColumn) {
                themeOptions.forEach { option ->
                    ThemeOptionCard(
                        option = option,
                        selected = selectedMode == option.mode,
                        enabled = enabled,
                        onClick = { onModeSelected(option.mode) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                themeOptions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(
                            H4nYDimensions.SpacingSmall
                        )
                    ) {
                        pair.forEach { option ->
                            ThemeOptionCard(
                                option = option,
                                selected = selectedMode == option.mode,
                                enabled = enabled,
                                onClick = {
                                    onModeSelected(option.mode)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    option: ThemeOption,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = H4nYShapes.Medium

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.background)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.primary
                    else colors.outline.copy(alpha = 0.5f),
                shape = shape
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(H4nYDimensions.SpacingSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXXSmall
        )
    ) {
        ThemePreview(option)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXXSmall
            )
        ) {
            Text(
                text = stringResource(option.titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )

            RadioButton(
                selected = selected,
                enabled = enabled,
                onClick = null
            )
        }

        Text(
            text = stringResource(option.descriptionRes),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ThemePreview(option: ThemeOption) {
    val shape = H4nYShapes.Small

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(option.background)
            .border(1.dp, Color.Gray, shape)
            .padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.55f)
                .height(5.dp)
                .clip(shape)
                .background(option.accent)
        )

        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(shape)
                .background(option.surface)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(3) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(shape)
                        .background(option.surface)
                )
            }
        }
    }
}
