package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYShapes
import com.h4ny.kernelmanager.ui.theme.H4nYTypography
import com.h4ny.kernelmanager.ui.theme.h4nyColors

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Theme-aware status indicator and compact status chip.
 * Presentation only: does not detect diagnostic states.
 */
enum class H4nYStatus(
    val defaultLabelRes: Int,
    @param:DrawableRes val defaultIconRes: Int
) {
    AVAILABLE(
        R.string.common_available,
        R.drawable.ic_status_available
    ),
    WARNING(
        R.string.common_warning,
        R.drawable.ic_status_warning
    ),
    UNAVAILABLE(
        R.string.common_unavailable,
        R.drawable.ic_status_unavailable
    ),
    NOT_VERIFIED(
        R.string.common_not_verified,
        R.drawable.ic_status_unknown
    )
}

enum class H4nYStatusVariant {
    INDICATOR,
    CHIP
}

@Composable
fun H4nYStatusIndicator(
    status: H4nYStatus,
    modifier: Modifier = Modifier,
    variant: H4nYStatusVariant = H4nYStatusVariant.INDICATOR,
    label: String = stringResource(status.defaultLabelRes),
    showIcon: Boolean = true,
    @DrawableRes iconRes: Int = status.defaultIconRes
) {
    val semanticColors = MaterialTheme.h4nyColors

    val statusColor = when (status) {
        H4nYStatus.AVAILABLE -> semanticColors.success
        H4nYStatus.WARNING -> semanticColors.warning
        H4nYStatus.UNAVAILABLE -> semanticColors.error
        H4nYStatus.NOT_VERIFIED -> semanticColors.unknown
    }

    val content: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showIcon) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(
                        H4nYDimensions.IconSmall
                    )
                )
            }

            Text(
                text = label,
                style = H4nYTypography.Status,
                color = statusColor
            )
        }
    }

    when (variant) {
        H4nYStatusVariant.INDICATOR -> {
            Row(modifier = modifier) {
                content()
            }
        }

        H4nYStatusVariant.CHIP -> {
            Surface(
                modifier = modifier,
                shape = H4nYShapes.StatusChip,
                color = statusColor.copy(alpha = 0.08f),
                contentColor = statusColor,
                border = BorderStroke(
                    width = H4nYDimensions.BorderWidth,
                    color = statusColor.copy(alpha = 0.34f)
                ),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = H4nYDimensions.SpacingSmall,
                        vertical = H4nYDimensions.SpacingXXSmall
                    )
                ) {
                    content()
                }
            }
        }
    }
}
