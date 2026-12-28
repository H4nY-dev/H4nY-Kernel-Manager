package com.h4ny.kernelmanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography
import com.h4ny.kernelmanager.ui.theme.h4nyColors

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Reusable theme-aware information row for
 * device information and diagnostic values.
 */
@Composable
fun H4nYinfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    @DrawableRes iconRes: Int? = null,
    showDivider: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val colors = MaterialTheme.colorScheme

    H4nYinfoRow(
        label = label,
        modifier = modifier,
        iconRes = iconRes,
        showDivider = showDivider,
        iconTint = iconTint
    ) {
        Text(
            text = value,
            style = H4nYTypography.InfoValue,
            color = valueColor,
            textAlign = TextAlign.End
        )

        if (!unit.isNullOrBlank()) {
            Text(
                text = unit,
                style = H4nYTypography.MetricUnit,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.End
            )
        }
    }
}

/**
 * Information row with custom value content.
 * Supports status indicators and other UI components.
 */
@Composable
fun H4nYinfoRow(
    label: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    showDivider: Boolean = false,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueContent: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = H4nYDimensions.SpacingXSmall
                ),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingSmall
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(
                        H4nYDimensions.IconMedium
                    )
                )
            }

            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = H4nYTypography.InfoLabel,
                color = colors.onSurfaceVariant
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXXSmall
                )
            ) {
                valueContent()
            }
        }

        if (showDivider) {
            HorizontalDivider(
                thickness = H4nYDimensions.DividerThickness,
                color = semanticColors.outline
            )
        }
    }
}
