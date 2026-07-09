package dev.fabbas.securescan.feature.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LightbulbCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.fabbas.securescan.core.designsystem.component.EmptyStateContent
import dev.fabbas.securescan.core.designsystem.component.SecureScanCard
import dev.fabbas.securescan.core.designsystem.theme.LocalSpacing
import dev.fabbas.securescan.core.designsystem.theme.RiskLevel
import dev.fabbas.securescan.core.designsystem.theme.containerColor
import dev.fabbas.securescan.core.designsystem.theme.contentColor
import dev.fabbas.securescan.core.designsystem.theme.indicatorColor
import dev.fabbas.securescan.core.model.DetectedIssue
import dev.fabbas.securescan.core.model.RecommendedFix
import dev.fabbas.securescan.core.model.RiskSeverity
import dev.fabbas.securescan.core.model.ScanAnalysisResult
import dev.fabbas.securescan.core.model.SecurityChecklistItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    reportId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.summary_screen_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.summary_action_back_desc),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            is SummaryUiState.Success -> SummaryContent(
                result = state.result,
                innerPadding = innerPadding,
            )
            SummaryUiState.NoResult -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                EmptyStateContent(
                    icon = Icons.Outlined.Assessment,
                    title = stringResource(R.string.summary_no_result_title),
                    subtitle = stringResource(R.string.summary_no_result_subtitle),
                )
            }
        }
    }
}

@Composable
private fun SummaryContent(
    result: ScanAnalysisResult,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item {
            ScoreHeaderCard(
                score = result.score,
                severity = result.severity,
            )
        }

        if (result.detectedIssues.isNotEmpty()) {
            item {
                SectionHeader(stringResource(R.string.summary_issues_title))
            }
            items(result.detectedIssues, key = { it.title }) { issue ->
                IssueCard(issue = issue)
            }
        }

        if (result.recommendedFixes.isNotEmpty()) {
            item {
                SectionHeader(stringResource(R.string.summary_fixes_title))
            }
            items(result.recommendedFixes, key = { it.title }) { fix ->
                FixCard(fix = fix)
            }
        }

        item {
            SectionHeader(stringResource(R.string.summary_checklist_title))
        }
        item {
            ChecklistCard(items = result.checklist)
        }

        item { Spacer(Modifier.height(spacing.lg)) }
    }
}

@Composable
private fun ScoreHeaderCard(
    score: Int,
    severity: RiskSeverity,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val riskLevel = severity.toRiskLevel()

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.summary_score_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(spacing.xs))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = score.toString(),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = riskLevel.indicatorColor(),
                    )
                    Spacer(Modifier.width(spacing.xs))
                    Text(
                        text = stringResource(R.string.summary_out_of_100),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
            SeverityBadge(riskLevel = riskLevel, large = true)
        }
    }
}

@Composable
private fun IssueCard(
    issue: DetectedIssue,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(spacing.cardPadding)) {
            SeverityBadge(riskLevel = issue.severity.toRiskLevel(), large = false)
            Spacer(Modifier.height(spacing.sm))
            Text(
                text = issue.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(spacing.xs))
            Text(
                text = issue.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FixCard(
    fix: RecommendedFix,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(spacing.cardPadding),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.LightbulbCircle,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(spacing.sm))
            Column {
                Text(
                    text = fix.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(spacing.xs))
                Text(
                    text = fix.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ChecklistCard(
    items: List<SecurityChecklistItem>,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Column {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.cardPadding, vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (item.passed) Icons.Outlined.CheckCircle
                                      else Icons.Outlined.Cancel,
                        contentDescription = if (item.passed)
                            stringResource(R.string.summary_checklist_pass_desc)
                        else
                            stringResource(R.string.summary_checklist_fail_desc),
                        modifier = Modifier.size(18.dp),
                        tint = if (item.passed) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.width(spacing.sm))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.passed) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier,
    )
}

@Composable
private fun SeverityBadge(
    riskLevel: RiskLevel,
    large: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = riskLevel.containerColor(),
    ) {
        Text(
            text = riskLevel.label,
            style = if (large) MaterialTheme.typography.labelLarge
                    else MaterialTheme.typography.labelSmall,
            color = riskLevel.contentColor(),
            modifier = Modifier.padding(
                horizontal = if (large) 12.dp else 8.dp,
                vertical = if (large) 6.dp else 3.dp,
            ),
        )
    }
}

private fun RiskSeverity.toRiskLevel(): RiskLevel = when (this) {
    RiskSeverity.CRITICAL -> RiskLevel.CRITICAL
    RiskSeverity.HIGH     -> RiskLevel.HIGH
    RiskSeverity.MEDIUM   -> RiskLevel.MEDIUM
    RiskSeverity.LOW      -> RiskLevel.LOW
    RiskSeverity.INFO     -> RiskLevel.INFO
}
