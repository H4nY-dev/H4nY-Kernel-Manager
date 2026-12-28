package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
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
 * Presentation states for unavailable diagnostic content.
 */
enum class H4nYEmptyStateType(
    val defaultTitleRes: Int,
    val defaultDescriptionRes: Int,
    @param:DrawableRes val defaultIconRes: Int
) {
    NO_DATA(
        R.string.empty_no_data,
        R.string.empty_monitoring,
        R.drawable.ic_empty_no_data
    ),

    PERMISSION_REQUIRED(
        R.string.empty_root_required,
        R.string.empty_root_description,
        R.drawable.ic_empty_permission
    ),

    UNSUPPORTED(
        R.string.empty_unsupported,
        R.string.empty_unsupported_description,
        R.drawable.ic_empty_unsupported
    ),

    ERROR(
        R.string.empty_read_error,
        R.string.empty_read_error_description,
        R.drawable.ic_empty_error
    )
}

enum class H4nYEmptyStateVariant {
    STANDARD,
    COMPACT
}

/**
 * Theme-aware empty state content.
 *
 * Can be embedded inside H4nYcard or another container.
 *
 * This component does not detect diagnostic states,
 * request root permissions or execute kernel operations.
 * Optional actions are delegated to the caller.
 */
@Composable
fun H4nYEmptyState(
    type: H4nYEmptyStateType,
    modifier: Modifier = Modifier,
    variant: H4nYEmptyStateVariant = H4nYEmptyStateVariant.STANDARD,
    title: String = stringResource(type.defaultTitleRes),
    description: String = stringResource(type.defaultDescriptionRes),
    @DrawableRes iconRes: Int = type.defaultIconRes,
    showIcon: Boolean = true,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionEnabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val stateColor = when (type) {
        H4nYEmptyStateType.NO_DATA ->
            semanticColors.information

        H4nYEmptyStateType.PERMISSION_REQUIRED ->
            semanticColors.warning

        H4nYEmptyStateType.UNSUPPORTED ->
            semanticColors.unknown

        H4nYEmptyStateType.ERROR ->
            semanticColors.error
    }

    val action: @Composable () -> Unit = {
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            EmptyStateAction(
                label = actionLabel,
                color = stateColor,
                enabled = actionEnabled,
                onClick = onAction
            )
        }
    }

    when (variant) {
        H4nYEmptyStateVariant.STANDARD -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(H4nYDimensions.SpacingXLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingSmall
                )
            ) {
                if (showIcon) {
                    Box(
                        modifier = Modifier
                            .size(
                                H4nYDimensions.IconXXLarge +
                                    H4nYDimensions.SpacingXSmall
                            )
                            .background(
                                color = stateColor.copy(alpha = 0.08f),
                                shape = H4nYShapes.Circle
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = stateColor,
                            modifier = Modifier.size(
                                H4nYDimensions.IconXLarge
                            )
                        )
                    }
                }

                Text(
                    text = title,
                    style = H4nYTypography.CardTitle,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )

                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        style = H4nYTypography.Body,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                action()
            }
        }

        H4nYEmptyStateVariant.COMPACT -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(H4nYDimensions.SpacingSmall),
                horizontalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingSmall
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showIcon) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(
                            H4nYDimensions.IconLarge
                        )
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXXSmall
                    )
                ) {
                    Text(
                        text = title,
                        style = H4nYTypography.CardTitle,
                        color = colors.onSurface
                    )

                    if (description.isNotBlank()) {
                        Text(
                            text = description,
                            style = H4nYTypography.Caption,
                            color = colors.onSurfaceVariant
                        )
                    }

                    action()
                }
            }
        }
    }
}

@Composable
private fun EmptyStateAction(
    label: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.heightIn(
            min = H4nYDimensions.MinimumTouchTarget
        ),
        shape = H4nYShapes.Button,
        border = BorderStroke(
            width = H4nYDimensions.BorderWidth,
            color = if (enabled) {
                color
            } else {
                MaterialTheme.h4nyColors.outline
            }
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color
        )
    ) {
        Text(
            text = label,
            style = H4nYTypography.Body
        )
    }
}
