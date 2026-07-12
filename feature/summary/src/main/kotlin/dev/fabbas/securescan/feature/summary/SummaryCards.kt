package dev.fabbas.securescan.feature.summary

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.fabbas.securescan.core.designsystem.component.SecureScanCard
import dev.fabbas.securescan.core.designsystem.theme.LocalSpacing
import dev.fabbas.securescan.core.designsystem.theme.RiskLevel
import dev.fabbas.securescan.core.designsystem.theme.containerColor
import dev.fabbas.securescan.core.designsystem.theme.contentColor
import dev.fabbas.securescan.core.designsystem.theme.indicatorColor
import dev.fabbas.securescan.core.model.DetectedIssue
import dev.fabbas.securescan.core.model.RecommendedFix
import dev.fabbas.securescan.core.model.RiskSeverity
import dev.fabbas.securescan.core.model.SecurityChecklistItem

@Composable
internal fun IssueDetailCard(
    issue: DetectedIssue,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val riskLevel = issue.severity.toRiskLevel()
    var expanded by rememberSaveable { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "chevron_rotation",
    )
    val toggleLabel = stringResource(
        if (expanded) R.string.summary_issue_collapse_label
        else R.string.summary_issue_expand_label,
    )

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clickable(onClickLabel = toggleLabel) { expanded = !expanded }
                .height(IntrinsicSize.Min)
                .animateContentSize(tween(durationMillis = 220, easing = FastOutSlowInEasing)),
        ) {
            // Severity accent strip — severity is also carried by the badge text,
            // so color is never the sole signal
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(riskLevel.indicatorColor()),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(spacing.cardPadding),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = issue.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(spacing.sm))
                    SeverityBadge(riskLevel = riskLevel, large = false)
                    Spacer(Modifier.width(spacing.sm))
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = chevronRotation },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(spacing.xs))
                Text(
                    text = issue.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (expanded) {
                    Spacer(Modifier.height(spacing.sm))
                    Text(
                        text = issue.severity.actionGuidance(),
                        style = MaterialTheme.typography.labelMedium,
                        color = riskLevel.indicatorColor(),
                    )
                }
            }
        }
    }
}

@Composable
internal fun RecommendedFixCard(
    fix: RecommendedFix,
    priority: Int,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val priorityDescription = stringResource(R.string.summary_fix_priority_desc, priority)

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(spacing.cardPadding),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clearAndSetSemantics { contentDescription = priorityDescription },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = priority.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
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
internal fun ChecklistCard(
    items: List<SecurityChecklistItem>,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val passedCount = items.count { it.passed }

    SecureScanCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Text(
                text = stringResource(
                    R.string.summary_checklist_passed_count,
                    passedCount,
                    items.size,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = spacing.cardPadding,
                    vertical = spacing.sm,
                ),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
internal fun SeverityBadge(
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

internal fun RiskSeverity.toRiskLevel(): RiskLevel = when (this) {
    RiskSeverity.CRITICAL -> RiskLevel.CRITICAL
    RiskSeverity.HIGH     -> RiskLevel.HIGH
    RiskSeverity.MEDIUM   -> RiskLevel.MEDIUM
    RiskSeverity.LOW      -> RiskLevel.LOW
    RiskSeverity.INFO     -> RiskLevel.INFO
}

@Composable
private fun RiskSeverity.actionGuidance(): String = when (this) {
    RiskSeverity.CRITICAL -> stringResource(R.string.summary_issue_action_critical)
    RiskSeverity.HIGH     -> stringResource(R.string.summary_issue_action_high)
    RiskSeverity.MEDIUM   -> stringResource(R.string.summary_issue_action_medium)
    RiskSeverity.LOW      -> stringResource(R.string.summary_issue_action_low)
    RiskSeverity.INFO     -> stringResource(R.string.summary_issue_action_info)
}
