package dev.fabbas.securescan.feature.summary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.delay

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

    // Staggered entrance: hero → verdict → issues → fixes/checklist
    var phase by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        phase = 1
        delay(300)
        phase = 2
        delay(150)
        phase = 3
        delay(150)
        phase = 4
    }

    val enterSpec = fadeIn(tween(380)) + slideInVertically(
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        initialOffsetY = { it / 6 },
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item {
            AnimatedVisibility(visible = phase >= 1, enter = enterSpec) {
                ScoreHeroCard(score = result.score, severity = result.severity)
            }
        }

        item {
            AnimatedVisibility(visible = phase >= 2, enter = enterSpec) {
                VerdictCard(severity = result.severity)
            }
        }

        if (result.detectedIssues.isNotEmpty()) {
            item {
                AnimatedVisibility(visible = phase >= 3, enter = enterSpec) {
                    SectionHeader(stringResource(R.string.summary_issues_title))
                }
            }
            items(result.detectedIssues, key = { it.title }) { issue ->
                AnimatedVisibility(visible = phase >= 3, enter = enterSpec) {
                    IssueCard(issue = issue)
                }
            }
        }

        if (result.recommendedFixes.isNotEmpty()) {
            item {
                AnimatedVisibility(visible = phase >= 4, enter = enterSpec) {
                    SectionHeader(stringResource(R.string.summary_fixes_title))
                }
            }
            items(result.recommendedFixes, key = { it.title }) { fix ->
                AnimatedVisibility(visible = phase >= 4, enter = enterSpec) {
                    FixCard(fix = fix)
                }
            }
        }

        item {
            AnimatedVisibility(visible = phase >= 4, enter = enterSpec) {
                SectionHeader(stringResource(R.string.summary_checklist_title))
            }
        }
        item {
            AnimatedVisibility(visible = phase >= 4, enter = enterSpec) {
                ChecklistCard(items = result.checklist)
            }
        }

        item { Spacer(Modifier.height(spacing.lg)) }
    }
}

@Composable
private fun ScoreHeroCard(
    score: Int,
    severity: RiskSeverity,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val riskLevel = severity.toRiskLevel()

    // Score count-up from 0 → score
    var targetScore by remember(score) { mutableIntStateOf(0) }
    LaunchedEffect(score) { targetScore = score }
    val animatedScore by animateIntAsState(
        targetValue = targetScore,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "score_count_up",
    )

    // Arc gauge grows from 0 → score/100
    var targetProgress by remember(score) { mutableFloatStateOf(0f) }
    LaunchedEffect(score) { targetProgress = score / 100f }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "arc_progress",
    )

    // Pulse: only active for CRITICAL; animates 1f ↔ 1.06f
    val infiniteTransition = rememberInfiniteTransition(label = "severity_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (riskLevel == RiskLevel.CRITICAL) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    val accessibilityLabel = stringResource(
        R.string.summary_score_accessibility,
        score,
        riskLevel.label,
    )
    val indicatorColor = riskLevel.indicatorColor()
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.summary_score_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(spacing.md))

            // Arc gauge with score text centered inside
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clearAndSetSemantics { contentDescription = accessibilityLabel },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 14.dp.toPx()
                    val diameter = size.minDimension - strokePx
                    val arcTopLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = (size.height - diameter) / 2f,
                    )
                    val arcSize = Size(diameter, diameter)
                    val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)

                    // Background track: full 270° sweep (opens at bottom)
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = stroke,
                    )

                    // Progress arc: animates to score percentage of 270°
                    if (animatedProgress > 0.005f) {
                        drawArc(
                            color = indicatorColor,
                            startAngle = 135f,
                            sweepAngle = 270f * animatedProgress,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = stroke,
                        )
                    }
                }

                // Score text sits in the visual center of the gauge arc
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset(y = (-10).dp),
                ) {
                    Text(
                        text = animatedScore.toString(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = indicatorColor,
                    )
                    Text(
                        text = stringResource(R.string.summary_out_of_100),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(spacing.sm))

            // Severity badge — pulses continuously for CRITICAL
            SeverityBadge(
                riskLevel = riskLevel,
                large = true,
                modifier = Modifier.graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                },
            )

            Spacer(Modifier.height(spacing.sm))
        }
    }
}

@Composable
private fun VerdictCard(
    severity: RiskSeverity,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = severity.verdictText(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(spacing.cardPadding),
        )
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = issue.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(spacing.sm))
                SeverityBadge(riskLevel = issue.severity.toRiskLevel(), large = false)
            }
            Spacer(Modifier.height(spacing.xs))
            Text(
                text = issue.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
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
                                else MaterialTheme.colorScheme.error,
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

@Composable
private fun RiskSeverity.verdictText(): String = when (this) {
    RiskSeverity.CRITICAL -> stringResource(R.string.summary_verdict_critical)
    RiskSeverity.HIGH     -> stringResource(R.string.summary_verdict_high)
    RiskSeverity.MEDIUM   -> stringResource(R.string.summary_verdict_medium)
    RiskSeverity.LOW      -> stringResource(R.string.summary_verdict_low)
    RiskSeverity.INFO     -> stringResource(R.string.summary_verdict_info)
}
