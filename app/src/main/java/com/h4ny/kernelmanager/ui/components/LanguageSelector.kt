package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.data.model.LanguageMode
import com.h4ny.kernelmanager.ui.localization.LocalLanguageSelection
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions

@Composable
fun LanguageSelector(
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val selection = LocalLanguageSelection.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
    ) {
        LanguageMode.entries.forEach { mode ->
            val selected = mode == selection.mode

            val name = stringResource(
                when (mode) {
                    LanguageMode.ENGLISH -> R.string.language_english
                    LanguageMode.CZECH -> R.string.language_czech
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = {
                            selection.onSelected(mode)
                        }
                    )
                    .padding(
                        vertical = H4nYDimensions.SpacingXSmall
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingSmall
                )
            ) {
                RadioButton(
                    selected = selected,
                    enabled = enabled,
                    onClick = null
                )

                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
