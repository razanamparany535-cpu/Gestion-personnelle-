package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CategorySummary
import com.example.model.CurrencyOption
import com.example.model.FinanceTransaction
import com.example.model.MonthSummary
import com.example.model.TransactionType
import com.example.ui.CalFinUiState
import com.example.ui.MoneyFormatter
import com.example.ui.SearchFilter
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthHeaderBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.max

@Composable
fun OverviewScreen(
    uiState: CalFinUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    onSelectOverviewType: (TransactionType) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSearchFilter: (SearchFilter) -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit,
    onGoToCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                MonthHeaderBar(
                    displayedMonth = uiState.displayedMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onGoToToday = onGoToToday,
                )
            }

            item(key = "comparison_card") {
                MonthlyFlowCard(
                    summary = uiState.monthSummary,
                    currency = uiState.currency,
                )
            }

            item(key = "breakdown_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_category_breakdown),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TypeTogglePill(
                        selectedType = uiState.overviewType,
                        onSelectType = onSelectOverviewType,
                    )
                }
            }

            if (uiState.categoryBreakdown.isEmpty()) {
                item(key = "breakdown_empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.BarChart,
                        title = stringResource(R.string.empty_overview_title),
                        subtitle = stringResource(R.string.empty_overview_subtitle),
                        actionLabel = stringResource(R.string.nav_calendar),
                        onAction = onGoToCalendar,
                    )
                }
            } else {
                item(key = "breakdown_card") {
                    CategoryBreakdownCard(
                        items = uiState.categoryBreakdown,
                        currency = uiState.currency,
                    )
                }
            }

            item(key = "search_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.label_search_results),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.label_search_placeholder),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_clear_search),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = LocalFinanceColors.current.cardBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_transactions_input"),
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilterChip(
                            selected = uiState.searchFilter == SearchFilter.ALL,
                            onClick = { onSelectSearchFilter(SearchFilter.ALL) },
                            label = { Text("Tout") },
                            modifier = Modifier.testTag("filter_all_chip"),
                        )
                        FilterChip(
                            selected = uiState.searchFilter == SearchFilter.EXPENSE,
                            onClick = { onSelectSearchFilter(SearchFilter.EXPENSE) },
                            label = { Text(stringResource(R.string.label_expense_plural)) },
                            modifier = Modifier.testTag("filter_expense_chip"),
                        )
                        FilterChip(
                            selected = uiState.searchFilter == SearchFilter.INCOME,
                            onClick = { onSelectSearchFilter(SearchFilter.INCOME) },
                            label = { Text(stringResource(R.string.label_income_plural)) },
                            modifier = Modifier.testTag("filter_income_chip"),
                        )
                    }
                }
            }

            if (uiState.filteredTransactions.isEmpty() && uiState.transactions.isNotEmpty()) {
                item(key = "search_empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = stringResource(R.string.empty_search_title),
                        subtitle = stringResource(R.string.empty_search_subtitle),
                    )
                }
            } else {
                items(
                    items = uiState.filteredTransactions,
                    key = { "overview_${it.id}" },
                ) { tx ->
                    TransactionRowCard(
                        transaction = tx,
                        currency = uiState.currency,
                        showDate = true,
                        onClick = { onEditTransaction(tx) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyFlowCard(
    summary: MonthSummary,
    currency: CurrencyOption,
) {
    val financeColors = LocalFinanceColors.current
    val maxVal = max(summary.totalIncome, summary.totalExpense).coerceAtLeast(1.0)
    val incomeRatio by animateFloatAsState(
        targetValue = (summary.totalIncome / maxVal).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "income_bar",
    )
    val expenseRatio by animateFloatAsState(
        targetValue = (summary.totalExpense / maxVal).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "expense_bar",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financeColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_monthly_comparison),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = MoneyFormatter.formatSigned(summary.netBalance, currency),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (summary.netBalance >= 0.0) financeColors.income else financeColors.expense,
                )
            }

            // Custom Canvas dual bar comparison
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val incomeBarColor = financeColors.income
            val expenseBarColor = financeColors.expense

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowBarRow(
                    label = stringResource(R.string.label_income_plural),
                    amountText = MoneyFormatter.format(summary.totalIncome, currency),
                    valueColor = incomeBarColor,
                    ratio = incomeRatio,
                    trackColor = trackColor,
                )
                FlowBarRow(
                    label = stringResource(R.string.label_expense_plural),
                    amountText = MoneyFormatter.format(summary.totalExpense, currency),
                    valueColor = expenseBarColor,
                    ratio = expenseRatio,
                    trackColor = trackColor,
                )
            }
        }
    }
}

@Composable
private fun FlowBarRow(
    label: String,
    amountText: String,
    valueColor: Color,
    ratio: Float,
    trackColor: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = amountText,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = valueColor,
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = trackColor,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                cornerRadius = radius,
            )
            if (ratio > 0f) {
                drawRoundRect(
                    color = valueColor,
                    topLeft = Offset.Zero,
                    size = Size(size.width * ratio.coerceAtLeast(0.03f), size.height),
                    cornerRadius = radius,
                )
            }
        }
    }
}

@Composable
private fun TypeTogglePill(
    selectedType: TransactionType,
    onSelectType: (TransactionType) -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            listOf(
                TransactionType.EXPENSE to stringResource(R.string.label_expense_plural),
                TransactionType.INCOME to stringResource(R.string.label_income_plural),
            ).forEach { (type, label) ->
                val selected = type == selectedType
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                        )
                        .clickable { onSelectType(type) }
                        .testTag("overview_toggle_${type.name.lowercase()}")
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    items: List<CategorySummary>,
    currency: CurrencyOption,
) {
    val financeColors = LocalFinanceColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financeColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items.forEach { item ->
                val animatedShare by animateFloatAsState(
                    targetValue = item.share.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 420),
                    label = "cat_share_${item.category.name}",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CategoryIconBadge(category = item.category, sizeDp = 38)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = stringResource(item.category.labelRes),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${(item.share * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = MoneyFormatter.format(item.total, currency),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedShare.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(item.category.accentColor),
                            )
                        }
                    }
                }
            }
        }
    }
}
