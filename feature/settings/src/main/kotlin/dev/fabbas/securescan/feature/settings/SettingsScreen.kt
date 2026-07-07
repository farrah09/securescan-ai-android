package dev.fabbas.securescan.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.fabbas.securescan.core.designsystem.component.EmptyStateContent

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyStateContent(
            icon = Icons.Outlined.Tune,
            title = stringResource(R.string.settings_empty_title),
            subtitle = stringResource(R.string.settings_empty_subtitle),
        )
    }
}
