package com.h4ny.kernelmanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LegalInformationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var czech by rememberSaveable {
        mutableStateOf(
            context.resources.configuration.locales[0].language == "cs"
        )
    }

    val asset = if (czech) {
        "legal/LICENSE-CS.md"
    } else {
        "legal/LICENSE"
    }

    val license by produceState<Result<String>?>(
        initialValue = null,
        key1 = asset
    ) {
        value = null
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(asset)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            }
        }
    }

    val scroll = rememberScrollState()

    LaunchedEffect(asset) {
        scroll.scrollTo(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.legal_back))
        }

        Text(
            text = stringResource(R.string.legal_title),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground
        )

        Text(
            text = stringResource(R.string.legal_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )

        HorizontalDivider()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(R.string.legal_application_license),
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        "H4nY-SAL-1.0",
                        color = colors.primary
                    )

                    Text(
                        stringResource(R.string.settings_source_available)
                    )

                    Text(
                        stringResource(R.string.legal_draft),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(stringResource(R.string.legal_language))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !czech,
                            onClick = { czech = false },
                            label = {
                                Text(stringResource(R.string.language_english))
                            }
                        )

                        FilterChip(
                            selected = czech,
                            onClick = { czech = true },
                            label = {
                                Text(stringResource(R.string.language_czech))
                            }
                        )
                    }
                }
            }

            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    val result = license

                    when {
                        result == null -> Text(
                            stringResource(R.string.legal_loading)
                        )

                        result.isSuccess -> Text(
                            text = result.getOrThrow(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )

                        else -> Text(
                            stringResource(R.string.legal_read_error),
                            color = colors.error
                        )
                    }
                }
            }

            ThirdPartyLicensesCard()

            Text(
                text = "© 2026 H4nY_dev",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}


@Composable
private fun ThirdPartyLicensesCard() {
    val colors = MaterialTheme.colorScheme

    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    var selected by rememberSaveable {
        mutableStateOf(-1)
    }

    val documents = listOf(
        R.string.legal_notices_title to
            "legal/THIRD-PARTY-NOTICES.md",
        R.string.legal_apache_title to
            "legal/licenses/Apache-2.0.txt",
        R.string.legal_protobuf_title to
            "legal/licenses/Protobuf-BSD-3-Clause.txt",
        R.string.legal_threetenbp_title to
            "legal/licenses/ThreeTenBP-BSD-3-Clause.txt",
        R.string.legal_boost_title to
            "legal/licenses/Boost-BSL-1.0.txt"
    )

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) {
                        expanded = !expanded
                        if (!expanded) selected = -1
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.legal_third_party
                        ),
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = stringResource(
                            R.string.legal_third_party_summary
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }

                LegalChevron(expanded = expanded, collapsedRotation = 0f)
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider()

                    documents.forEachIndexed { index, document ->
                        val opened = selected == index

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) {
                                    selected = if (opened) -1 else index
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(document.first),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            LegalChevron(expanded = opened, collapsedRotation = -90f)
                        }

                        AnimatedVisibility(visible = opened) {
                            LegalAssetText(asset = document.second)
                        }

                        if (index < documents.lastIndex) {
                            HorizontalDivider()
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.legal_third_party_review
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LegalAssetText(asset: String) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    val result by produceState<Result<String>?>(
        initialValue = null,
        key1 = asset
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(asset)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val current = result

            when {
                current == null -> Text(
                    stringResource(R.string.legal_loading)
                )

                current.isSuccess -> {
                    current.getOrThrow()
                        .split("\n\n")
                        .forEach { paragraph ->
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                }

                else -> Text(
                    text = stringResource(R.string.legal_read_error),
                    color = colors.error
                )
            }
        }
    }
}


@Composable
private fun LegalChevron(
    expanded: Boolean,
    collapsedRotation: Float = 0f
) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant

    val description = stringResource(
        if (expanded) {
            R.string.legal_collapse
        } else {
            R.string.legal_expand
        }
    )

    Canvas(
        modifier = Modifier
            .size(24.dp)
            .semantics {
                contentDescription = description
            }
    ) {
        val angle = Math.toRadians(
            (if (expanded) 180f else collapsedRotation)
                .toDouble()
        )

        val center = Offset(
            size.width / 2f,
            size.height / 2f
        )

        fun point(x: Float, y: Float): Offset {
            val dx = x * size.width
            val dy = y * size.height

            return Offset(
                center.x + (
                    dx * kotlin.math.cos(angle) -
                    dy * kotlin.math.sin(angle)
                ).toFloat(),
                center.y + (
                    dx * kotlin.math.sin(angle) +
                    dy * kotlin.math.cos(angle)
                ).toFloat()
            )
        }

        val left = point(-0.20f, -0.10f)
        val middle = point(0f, 0.10f)
        val right = point(0.20f, -0.10f)

        drawLine(
            color = color,
            start = left,
            end = middle,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = color,
            start = middle,
            end = right,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
