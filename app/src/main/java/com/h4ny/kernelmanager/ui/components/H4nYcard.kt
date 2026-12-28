package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYShapes
import com.h4ny.kernelmanager.ui.theme.h4nyColors

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Visual variants of the shared H4nYcard component.
 */
enum class H4nYcardVariant {
    STANDARD,
    OUTLINED,
    HIGHLIGHTED
}

/**
 * Shared theme-aware container for diagnostic content.
 *
 * Cards do not perform kernel operations or request
 * root permissions.
 */
@Composable
fun H4nYcard(
    modifier: Modifier = Modifier,
    variant: H4nYcardVariant = H4nYcardVariant.STANDARD,
    shape: Shape = H4nYShapes.Card,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    contentPadding: Dp = H4nYDimensions.CardPadding,
    contentSpacing: Dp = H4nYDimensions.CardContentSpacing,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val border = when (variant) {
        H4nYcardVariant.STANDARD -> null

        H4nYcardVariant.OUTLINED -> BorderStroke(
            width = H4nYDimensions.BorderWidth,
            color = semanticColors.outline
        )

        H4nYcardVariant.HIGHLIGHTED -> BorderStroke(
            width = H4nYDimensions.BorderWidth,
            color = colors.primary
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(
                contentSpacing
            ),
            content = content
        )
    }
}
