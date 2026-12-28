package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.R

/**
 * H4nY official in-app branding.
 *
 * Original neon colors are preserved.
 * No theme-dependent tint is applied.
 */
@Composable
fun H4nYBrandLogo(
    modifier: Modifier = Modifier,
    large: Boolean = false
) {
    Image(
        painter = painterResource(
            id = if (large) {
                R.drawable.h4ny_brand_about
            } else {
                R.drawable.h4ny_brand_dashboard
            }
        ),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(if (large) 112.dp else 56.dp)
            .clip(
                RoundedCornerShape(
                    if (large) 16.dp else 8.dp
                )
            )
    )
}
