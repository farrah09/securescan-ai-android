package dev.fabbas.securescan.feature.scan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.fabbas.securescan.core.designsystem.component.EmptyStateContent

@Composable
fun NewScanScreen(
    onNavigateToSummary: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        EmptyStateContent(
            icon = Icons.Outlined.ContentPaste,
            title = "Paste Your Report",
            subtitle = "Paste output from MobSF, apktool, jadx, or any\nstatic analysis tool to get an instant risk score.",
        )
    }
}
