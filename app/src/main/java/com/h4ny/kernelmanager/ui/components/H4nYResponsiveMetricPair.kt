package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Responsive pair of diagnostic metric cards.
 * Preserves large system font preferences.
 */
@Composable
fun H4nYResponsiveMetricPair(
    modifier: Modifier = Modifier,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val singleColumn =
            fontScale > 1.5f || maxWidth < 280.dp

        if (singleColumn) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXSmall
                )
            ) {
                Box(Modifier.fillMaxWidth()) {
                    first()
                }

                Box(Modifier.fillMaxWidth()) {
                    second()
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXSmall
                )
            ) {
                Box(Modifier.weight(1f)) {
                    first()
                }

                Box(Modifier.weight(1f)) {
                    second()
                }
            }
        }
    }
}
