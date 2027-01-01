package com.h4ny.kernelmanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography

/**
 * Shared diagnostic screen presentation.
 * Developer: H4nY_dev
 *
 * No monitoring, root requests or kernel writes.
 */
@Composable
fun H4nYDiagnosticLayout(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    horizontal = H4nYDimensions.ScreenHorizontalPadding,
                    vertical = H4nYDimensions.ScreenVerticalPadding
                ),
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.ScreenSectionSpacing
            )
        ) {
            DiagnosticHeader(title, subtitle, iconRes, accentColor)

            content()
        }
    }
}

/**
 * Lazy variant for live diagnostic pages. Stable section keys preserve
 * saveable expansion state and scroll anchors as live data changes.
 */
@Composable
fun H4nYLazyDiagnosticLayout(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    scrollState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            state = scrollState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = H4nYDimensions.ScreenHorizontalPadding,
                vertical = H4nYDimensions.ScreenVerticalPadding
            ),
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.ScreenSectionSpacing
            )
        ) {
            item(key = "diagnostic-header") {
                DiagnosticHeader(title, subtitle, iconRes, accentColor)
            }
            content()
        }
    }
}

@Composable
private fun DiagnosticHeader(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingSmall
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(
                H4nYDimensions.IconXXLarge
            )
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = H4nYTypography.ScreenTitle,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )

            Text(
                text = subtitle,
                style = H4nYTypography.Caption,
                color = colors.onSurfaceVariant
            )
        }
    }
}

/**
 * Read-only information section awaiting diagnostic data.
 */
@Composable
fun H4nYDiagnosticRows(
    title: String,
    labels: List<String>,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        H4nYsectionHeader(title = title)

        H4nYcard(
            variant = H4nYcardVariant.OUTLINED,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            labels.forEachIndexed { index, label ->
                H4nYinfoRow(
                    label = label,
                    value = "N/A",
                    showDivider = index < labels.lastIndex
                )
            }

            if (!note.isNullOrBlank()) {
                Text(
                    text = note,
                    style = H4nYTypography.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
