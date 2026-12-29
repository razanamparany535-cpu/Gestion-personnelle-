package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CurrencyOption
import com.example.model.FinanceTransaction
import com.example.model.MonthSummary
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.YearMonthKey
import com.example.ui.MoneyFormatter
import com.example.ui.theme.LocalFinanceColors

@Composable
fun MonthHeaderBar(
    displayedMonth: YearMonthKey,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCurrentMonth = displayedMonth == YearMonthKey.current()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.testTag("previous_month_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.action_previous_month),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Text(
                text = displayedMonth.formatFrenchMonthYear(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.testTag("next_month_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.action_next_month),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        if (!isCurrentMonth) {
            Surface(
                onClick = onGoToToday,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("today_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Today,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_today),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
fun MonthHeroCard(
    summary: MonthSummary,
    currency: CurrencyOption,
    modifier: Modifier = Modifier,
) {
    val financeColors = LocalFinanceColors.current
    val totalFlow = (summary.totalIncome + summary.totalExpense).coerceAtLeast(0.0)
    val incomeFraction = if (totalFlow > 0.0) (summary.totalIncome / totalFlow).toFloat() else 0.5f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(financeColors.heroStart, financeColors.heroEnd),
                ),
            )
            .drawBehind {
                // Subtle decorative botanical arcs for depth
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.92f, size.height * 0.1f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.04f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * 0.08f, size.height * 0.95f),
                )
            }
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.label_monthly_balance).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = MoneyFormatter.formatSigned(summary.netBalance, currency),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (summary.totalIncome > 0.0) {
                    val savingsText = "${summary.savingsRatePercent}%"
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = savingsText,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (summary.savingsRatePercent >= 0) {
                                    Color(0xFFA7F3D0)
                                } else {
                                    Color(0xFFFECACA)
                                },
                            )
                            Text(
                                text = "épargne",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeroFlowPill(
                    label = stringResource(R.string.label_income_plural),
                    amountText = MoneyFormatter.format(summary.totalIncome, currency, showSign = summary.totalIncome > 0),
                    icon = Icons.Rounded.ArrowDownward,
                    badgeColor = Color(0xFF34D399),
                    modifier = Modifier.weight(1f),
                )
                HeroFlowPill(
                    label = stringResource(R.string.label_expense_plural),
                    amountText = MoneyFormatter.format(summary.totalExpense, currency, isExpense = summary.totalExpense > 0),
                    icon = Icons.Rounded.ArrowUpward,
                    badgeColor = Color(0xFFFCA5A5),
                    modifier = Modifier.weight(1f),
                )
            }

            // Slim dual-segment cashflow ratio bar
            if (totalFlow > 0.0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                ) {
                    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        if (incomeFraction > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .weight(incomeFraction.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .background(Color(0xFF34D399)),
                            )
                        }
                        if (1f - incomeFraction > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .weight((1f - incomeFraction).coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .background(Color(0xFFF87171)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroFlowPill(
    label: String,
    amountText: String,
    icon: ImageVector,
    badgeColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(16.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
            )
            Text(
                text = amountText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CategoryIconBadge(
    category: TransactionCategory,
    sizeDp: Int = 42,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape((sizeDp / 3).dp))
            .background(category.accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = category.accentColor,
            modifier = Modifier.size((sizeDp * 0.52f).dp),
        )
    }
}

@Composable
fun TransactionRowCard(
    transaction: FinanceTransaction,
    currency: CurrencyOption,
    showDate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val financeColors = LocalFinanceColors.current
    val isIncome = transaction.transactionType == TransactionType.INCOME
    val category = transaction.categoryEnum
    val categoryName = stringResource(category.labelRes)
    val editDesc = stringResource(R.string.cd_edit_item, transaction.title)
    val amountText = if (isIncome) {
        MoneyFormatter.format(transaction.amount, currency, showSign = true)
    } else {
        MoneyFormatter.format(transaction.amount, currency, isExpense = true)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financeColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = editDesc }
            .testTag("transaction_card_${transaction.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryIconBadge(category = category, sizeDp = 42)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = buildString {
                    append(categoryName)
                    if (showDate) {
                        append(" • ")
                        append(transaction.parsedDate.formatFrenchShort())
                    }
                    if (transaction.note.isNotBlank()) {
                        append(" • ")
                        append(transaction.note)
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold,
                ),
                color = if (isIncome) financeColors.income else financeColors.expense,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val financeColors = LocalFinanceColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financeColors.cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    onClick = onAction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(0.dp, Color.Transparent, CircleShape)
                        .testTag("empty_state_action_button"),
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}
