package com.h4ny.kernelmanager.ui.components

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

                        NavigationBarItem(
                            destination = destination,
                            selected = selected,
                            onClick = {
                                onDestinationSelected(destination)
                            },
                            modifier = Modifier.weight(1f)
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

    val contentColor = if (selected) {
        colors.primary
    } else {
        colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .heightIn(min = H4nYDimensions.NavigationItemMinHeight)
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

        Text(
            text = destination.title,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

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
