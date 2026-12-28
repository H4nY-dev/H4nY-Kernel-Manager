package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYShapes
import androidx.compose.ui.unit.sp
import com.h4ny.kernelmanager.ui.navigation.NavigationDestination
import com.h4ny.kernelmanager.ui.navigation.iconRes

@Composable
fun H4nYBottomNavigationBar(
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val largeText = LocalDensity.current.fontScale > 1.5f

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            HorizontalDivider(
                thickness = H4nYDimensions.DividerThickness,
                color = colors.onSurface.copy(alpha = 0.12f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Horizontal +
                                WindowInsetsSides.Bottom
                        )
                    )
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavigationDestination.bottomBarDestinations
                    .forEach { destination ->

                        val selected =
                            destination == selectedDestination

                        val itemModifier = when {
                            !largeText -> Modifier.weight(1f)
                            selected -> Modifier
                                .weight(1f)
                                .widthIn(min = 48.dp)
                            else -> Modifier.width(48.dp)
                        }

                        NavigationBarItem(
                            destination = destination,
                            selected = selected,
                            onClick = {
                                onDestinationSelected(destination)
                            },
                            modifier = itemModifier
                        )
                    }
            }
        }
    }
}

@Composable
private fun NavigationBarItem(
    destination: NavigationDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val largeText = LocalDensity.current.fontScale > 1.5f

    val localizedTitle = stringResource(destination.titleRes)

    val contentColor = if (selected) {
        colors.primary
    } else {
        colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .heightIn(min = H4nYDimensions.NavigationItemMinHeight)
            .then(
                if (largeText && !selected) {
                    Modifier.semantics {
                        contentDescription = localizedTitle
                    }
                } else {
                    Modifier
                }
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab
            )
            .padding(
                horizontal = 2.dp,
                vertical = H4nYDimensions.SpacingXSmall
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(
                id = destination.iconRes
            ),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(H4nYDimensions.NavigationIconSize)
        )

        Spacer(modifier = Modifier.height(H4nYDimensions.SpacingXXSmall))

        if (!largeText || selected) {
            Text(
                text = localizedTitle,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = if (selected) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                textAlign = TextAlign.Center,
                maxLines = if (largeText) Int.MAX_VALUE else 1,
                overflow = if (largeText) {
                    TextOverflow.Clip
                } else {
                    TextOverflow.Ellipsis
                }
            )
        }

        Spacer(modifier = Modifier.height(5.dp))

        Box(
            modifier = Modifier
                .width(H4nYDimensions.NavigationIndicatorWidth)
                .height(H4nYDimensions.NavigationIndicatorHeight)
                .clip(H4nYShapes.NavigationIndicator)
                .background(
                    if (selected) {
                        colors.primary
                    } else {
                        Color.Transparent
                    }
                )
        )
    }
}
