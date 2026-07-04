package dev.fabbas.securescan.feature.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.fabbas.securescan.core.designsystem.component.EmptyStateContent

@Composable
fun HistoryScreen(
    onNavigateToSummary: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyStateContent(
            icon = Icons.Outlined.History,
            title = "No Scans Yet",
            subtitle = "Your analyzed reports will appear here.\nRun your first scan to get started.",
        )
    }
}
