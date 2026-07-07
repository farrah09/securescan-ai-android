package dev.fabbas.securescan.feature.scan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.fabbas.securescan.core.designsystem.component.SecureScanCard
import dev.fabbas.securescan.core.designsystem.theme.LocalSpacing

@Composable
fun NewScanScreen(
    onNavigateToSummary: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewScanViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val currentOnNavigateToSummary by rememberUpdatedState(onNavigateToSummary)

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ScanInputEffect.NavigateToSummary ->
                    currentOnNavigateToSummary(effect.reportId)
            }
        }
    }

    NewScanContent(
        state = state,
        onIntent = viewModel::handleIntent,
        modifier = modifier,
    )
}

@Composable
internal fun NewScanContent(
    state: ScanInputState,
    onIntent: (ScanInputIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current

    var cardVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cardVisible = true }

    // Resolve error string in composable scope (not inside a lambda)
    val errorText = when (val err = state.error) {
        ScanInputError.EmptyInput -> stringResource(R.string.scan_error_empty_input)
        is ScanInputError.TooShort -> stringResource(
            R.string.scan_error_too_short,
            err.minimum,
            err.current,
        )
        null -> ""
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(spacing.screenPadding),
        ) {
            Spacer(Modifier.height(spacing.md))

            Text(
                text = stringResource(R.string.scan_screen_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(spacing.xs))
            Text(
                text = stringResource(R.string.scan_screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(spacing.lg))

            // Input card — animated entrance
            AnimatedVisibility(
                visible = cardVisible,
                enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 8 },
            ) {
                SecureScanCard(modifier = Modifier.fillMaxWidth()) {
                    // Label row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = spacing.cardPadding,
                                vertical = spacing.sm,
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.scan_input_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (state.phase != ScanInputState.Phase.Empty) {
                            Text(
                                text = pluralStringResource(
                                    id = R.plurals.scan_input_char_count,
                                    count = state.input.length,
                                    state.input.length,
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.phase == ScanInputState.Phase.Valid)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Text input
                    TextField(
                        value = state.input,
                        onValueChange = { onIntent(ScanInputIntent.UpdateInput(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.scan_input_placeholder),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Action row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.sm, vertical = spacing.xs),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { onIntent(ScanInputIntent.LoadSample) }) {
                            Icon(
                                imageVector = Icons.Outlined.ContentPaste,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(spacing.xs))
                            Text(stringResource(R.string.scan_action_load_sample))
                        }

                        if (state.phase != ScanInputState.Phase.Empty) {
                            IconButton(onClick = { onIntent(ScanInputIntent.ClearInput) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = stringResource(R.string.scan_action_clear_desc),
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(spacing.sm))

            // Validation error — animated fade + expand
            AnimatedVisibility(
                visible = state.phase == ScanInputState.Phase.Invalid,
                enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(150)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Spacer(Modifier.height(spacing.md))
        }

        // Analyze button — pinned outside scroll, always visible
        // Material 3 Button transitions opacity/color automatically when enabled changes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.screenPadding),
        ) {
            Button(
                onClick = { onIntent(ScanInputIntent.Analyze) },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.phase == ScanInputState.Phase.Valid,
            ) {
                Text(stringResource(R.string.scan_action_analyze))
            }
        }
    }
}
