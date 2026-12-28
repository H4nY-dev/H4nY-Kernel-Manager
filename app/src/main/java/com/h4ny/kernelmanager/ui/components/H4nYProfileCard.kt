package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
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
 * Presentation model for kernel performance profiles.
 *
 * These identifiers do not contain kernel configuration
 * values and do not perform privileged operations.
 */
enum class H4nYProfile(
    val titleRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    BATTERY(
        titleRes = R.string.profile_battery,
        iconRes = R.drawable.ic_profile_battery
    ),

    BALANCED(
        titleRes = R.string.profile_balanced,
        iconRes = R.drawable.ic_profile_balanced
    ),

    PERFORMANCE(
        titleRes = R.string.profile_performance,
        iconRes = R.drawable.ic_profile_performance
    )
}

/**
 * Externally controlled presentation state.
 *
 * ACTIVE must only represent a verified applied profile
 * when connected to production kernel controls.
 */
enum class H4nYProfileState {
    INACTIVE,
    ACTIVE,
    UNAVAILABLE
}

@Composable
private fun H4nYProfile.resolveAccentColor(): Color {
    val colors = MaterialTheme.h4nyColors

    return when (this) {
        H4nYProfile.BATTERY -> colors.batteryProfile
        H4nYProfile.BALANCED -> colors.balancedProfile
        H4nYProfile.PERFORMANCE -> colors.performanceProfile
    }
}

/**
 * Theme-aware, stateless performance profile card.
 *
 * Selection is delegated to the caller. The component
 * never requests root, writes kernel parameters, stores
 * preferences or assumes that a requested profile was
 * successfully applied.
 *
 * An unavailable card cannot dispatch selection events.
 */
@Composable
fun H4nYProfileCard(
    profile: H4nYProfile,
    state: H4nYProfileState,
    modifier: Modifier = Modifier,
    onClick: ((H4nYProfile) -> Unit)? = null,
    labelStyle: TextStyle = H4nYTypography.Body.copy(
        fontWeight = FontWeight.SemiBold
    ),
    matchGroupHeight: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val accentColor = profile.resolveAccentColor()

    val isActive = state == H4nYProfileState.ACTIVE
    val isUnavailable = state == H4nYProfileState.UNAVAILABLE

    val canSelect = !isUnavailable && onClick != null

    val borderColor = if (isActive) {
        accentColor
    } else {
        semanticColors.outline
    }

    val borderWidth = if (isActive) {
        2.dp
    } else {
        H4nYDimensions.BorderWidth
    }

    val iconColor = if (isUnavailable) {
        semanticColors.unknown
    } else {
        accentColor
    }

    val labelColor = if (isUnavailable) {
        semanticColors.unknown
    } else {
        colors.onSurface
    }

    val description = when (state) {
        H4nYProfileState.ACTIVE -> stringResource(R.string.common_active)
        H4nYProfileState.INACTIVE -> stringResource(R.string.common_inactive)
        H4nYProfileState.UNAVAILABLE -> stringResource(R.string.common_unavailable)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(
                minWidth = H4nYDimensions.MinimumTouchTarget,
                minHeight = H4nYDimensions.MinimumTouchTarget
            ),
        shape = H4nYShapes.ProfileCard,
        color = colors.surface,
        contentColor = labelColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = borderWidth,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (matchGroupHeight) {
                        Modifier.fillMaxHeight()
                    } else {
                        Modifier
                    }
                )
                .selectable(
                    selected = isActive,
                    enabled = canSelect,
                    role = Role.RadioButton,
                    onClick = {
                        if (canSelect) {
                            onClick?.invoke(profile)
                        }
                    }
                )
                .semantics(mergeDescendants = true) {
                    stateDescription = description

                    if (!canSelect) {
                        disabled()
                    }
                }
                .padding(
                    horizontal = H4nYDimensions.SpacingXXSmall,
                    vertical = H4nYDimensions.SpacingSmall
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall,
                Alignment.CenterVertically
            )
        ) {
            Icon(
                painter = painterResource(profile.iconRes),
                contentDescription = null,
                modifier = Modifier.size(
                    H4nYDimensions.IconXLarge
                ),
                tint = iconColor
            )

            Text(
                text = stringResource(profile.titleRes),
                modifier = Modifier.fillMaxWidth(),
                style = labelStyle,
                color = labelColor,
                textAlign = TextAlign.Center,
                softWrap = true
            )
        }
    }
}


/**
 * Shared adaptive layout for performance profile cards.
 *
 * Uses a common label size for all profiles.
 * Falls back to a vertical layout rather than reducing
 * text below the minimum supported typography size.
 *
 * Selection remains externally controlled.
 */
@Composable
fun H4nYProfileGroup(
    stateFor: (H4nYProfile) -> H4nYProfileState,
    modifier: Modifier = Modifier,
    onClick: ((H4nYProfile) -> Unit)? = null
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val baseStyle = H4nYTypography.Body.copy(
        fontWeight = FontWeight.SemiBold
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val profiles = H4nYProfile.entries
        val profileTitles = profiles.map {
            stringResource(it.titleRes)
        }

        val gapPx = with(density) {
            H4nYDimensions.SpacingXSmall.roundToPx()
        }

        val paddingPx = with(density) {
            H4nYDimensions.SpacingXXSmall.roundToPx()
        }

        val minTouchPx = with(density) {
            H4nYDimensions.MinimumTouchTarget.roundToPx()
        }

        val cardWidthPx = if (constraints.hasBoundedWidth) {
            (
                constraints.maxWidth -
                    gapPx * (profiles.size - 1)
            ) / profiles.size
        } else {
            0
        }

        // Reserve a small rounding margin.
        val labelWidthPx = (
            cardWidthPx - paddingPx * 2 - 2
        ).coerceAtLeast(0)

        fun fits(style: TextStyle): Boolean {
            if (labelWidthPx <= 0) return false

            return profileTitles.all { title ->
                !textMeasurer.measure(
                    text = AnnotatedString(title),
                    style = style,
                    softWrap = false,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    constraints = Constraints(
                        maxWidth = labelWidthPx
                    )
                ).hasVisualOverflow
            }
        }

        val originalSize = baseStyle.fontSize.value
        val minimumSize = minOf(originalSize, 12f)

        var candidateSize = originalSize
        var selectedStyle = baseStyle
        var labelsFit = fits(selectedStyle)

        while (!labelsFit && candidateSize > minimumSize) {
            candidateSize = (
                candidateSize - 0.5f
            ).coerceAtLeast(minimumSize)

            selectedStyle = baseStyle.copy(
                fontSize = candidateSize.sp
            )

            labelsFit = fits(selectedStyle)
        }

        val useHorizontalLayout =
            labelsFit && cardWidthPx >= minTouchPx

        if (useHorizontalLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXSmall
                )
            ) {
                profiles.forEach { profile ->
                    H4nYProfileCard(
                        profile = profile,
                        state = stateFor(profile),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = onClick,
                        labelStyle = selectedStyle,
                        matchGroupHeight = true
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXSmall
                )
            ) {
                profiles.forEach { profile ->
                    H4nYProfileCard(
                        profile = profile,
                        state = stateFor(profile),
                        onClick = onClick,
                        labelStyle = baseStyle
                    )
                }
            }
        }
    }
}
