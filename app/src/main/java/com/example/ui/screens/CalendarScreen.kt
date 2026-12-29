package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.model.CalendarDate
import com.example.model.CurrencyOption
import com.example.model.DaySummary
import com.example.model.FinanceTransaction
import com.example.model.MonthSummary
import com.example.model.YearMonthKey
import com.example.ui.CalFinUiState
import com.example.ui.MoneyFormatter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthHeaderBar
import com.example.ui.components.MonthHeroCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.LocalFinanceColors

@Composable
fun CalendarScreen(
    uiState: CalFinUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    onSelectDate: (CalendarDate) -> Unit,
    onAddForDate: (CalendarDate) -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 780.dp
        if (isExpanded) {
            // Canonical list-detail split layout for tablets / landscape foldables
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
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
                    item(key = "hero") {
                        MonthHeroCard(summary = uiState.monthSummary, currency = uiState.currency)
                    }
                    item(key = "grid") {
                        CalendarGridCard(
                            displayedMonth = uiState.displayedMonth,
                            selectedDate = uiState.selectedDate,
                            monthSummary = uiState.monthSummary,
                            onSelectDate = onSelectDate,
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item(key = "day_header") {
                        SelectedDayHeader(
                            selectedDate = uiState.selectedDate,
                            daySummary = uiState.monthSummary.byDay[uiState.selectedDate],
                            currency = uiState.currency,
                            onAddForDate = { onAddForDate(uiState.selectedDate) },
                        )
                    }
                    if (uiState.selectedDayTransactions.isEmpty()) {
                        item(key = "day_empty") {
                            EmptyStateCard(
                                icon = Icons.Rounded.EventNote,
                                title = stringResource(R.string.empty_day_title),
                                subtitle = stringResource(R.string.empty_day_subtitle),
                                actionLabel = stringResource(R.string.action_add_transaction),
                                onAction = { onAddForDate(uiState.selectedDate) },
                            )
                        }
                    } else {
                        items(
                            items = uiState.selectedDayTransactions,
                            key = { it.id },
                        ) { tx ->
                            TransactionRowCard(
                                transaction = tx,
                                currency = uiState.currency,
                                showDate = false,
                                onClick = { onEditTransaction(tx) },
                            )
                        }
                    }
                }
            }
        } else {
            // Compact vertical scroll layout
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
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
                item(key = "hero") {
                    MonthHeroCard(summary = uiState.monthSummary, currency = uiState.currency)
                }
                item(key = "grid") {
                    CalendarGridCard(
                        displayedMonth = uiState.displayedMonth,
                        selectedDate = uiState.selectedDate,
                        monthSummary = uiState.monthSummary,
                        onSelectDate = onSelectDate,
                    )
                }
                item(key = "day_header") {
                    SelectedDayHeader(
                        selectedDate = uiState.selectedDate,
                        daySummary = uiState.monthSummary.byDay[uiState.selectedDate],
                        currency = uiState.currency,
                        onAddForDate = { onAddForDate(uiState.selectedDate) },
                    )
                }
                if (uiState.selectedDayTransactions.isEmpty()) {
                    item(key = "day_empty") {
                        EmptyStateCard(
                            icon = Icons.Rounded.EventNote,
                            title = stringResource(R.string.empty_day_title),
                            subtitle = stringResource(R.string.empty_day_subtitle),
                            actionLabel = stringResource(R.string.action_add_transaction),
                            onAction = { onAddForDate(uiState.selectedDate) },
                        )
                    }
                } else {
                    items(
                        items = uiState.selectedDayTransactions,
                        key = { it.id },
                    ) { tx ->
                        TransactionRowCard(
                            transaction = tx,
                            currency = uiState.currency,
                            showDate = false,
                            onClick = { onEditTransaction(tx) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarGridCard(
    displayedMonth: YearMonthKey,
    selectedDate: CalendarDate,
    monthSummary: MonthSummary,
    onSelectDate: (CalendarDate) -> Unit,
) {
    val financeColors = LocalFinanceColors.current
    val today = remember { CalendarDate.today() }
    val weekdayLabels = listOf(
        stringResource(R.string.weekday_mon),
        stringResource(R.string.weekday_tue),
        stringResource(R.string.weekday_wed),
        stringResource(R.string.weekday_thu),
        stringResource(R.string.weekday_fri),
        stringResource(R.string.weekday_sat),
        stringResource(R.string.weekday_sun),
    )

    val cells = remember(displayedMonth) {
        val leadingEmpty = displayedMonth.firstDayOfWeekMondayFirst()
        val daysCount = displayedMonth.daysInMonth()
        val totalSlots = leadingEmpty + daysCount
        val rows = (totalSlots + 6) / 7
        buildList<CalendarDate?> {
            repeat(leadingEmpty) { add(null) }
            for (d in 1..daysCount) {
                add(CalendarDate(displayedMonth.year, displayedMonth.month, d))
            }
            while (size < rows * 7) {
                add(null)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financeColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calendar_grid_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Weekday row
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEachIndexed { index, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (index >= 5) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Week rows
            val weeks = cells.chunked(7)
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Box(modifier = Modifier.weight(1f).height(56.dp))
                        } else {
                            CalendarDayCell(
                                date = date,
                                summary = monthSummary.byDay[date],
                                isSelected = date == selectedDate,
                                isToday = date == today,
                                onClick = { onSelectDate(date) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: CalendarDate,
    summary: DaySummary?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val financeColors = LocalFinanceColors.current
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary
            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            summary != null && summary.count > 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        animationSpec = spring(),
        label = "cell_bg",
    )
    val dayNumberColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val hasIncome = (summary?.income ?: 0.0) > 0.0
    val hasExpense = (summary?.expense ?: 0.0) > 0.0
    val semanticLabel = buildString {
        append(date.formatFrenchFull())
        if (isSelected) append(", sélectionné")
        if (hasIncome) append(", contient des revenus")
        if (hasExpense) append(", contient des dépenses")
    }

    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = semanticLabel }
            .testTag("calendar_day_${date.toIsoString()}")
            .padding(vertical = 5.dp, horizontal = 2.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = dayNumberColor,
                maxLines = 1,
            )

            if (hasIncome) {
                Text(
                    text = "+${MoneyFormatter.formatCompactForCell(summary!!.income)}",
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) Color(0xFFA7F3D0) else financeColors.income,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
            if (hasExpense) {
                Text(
                    text = "−${MoneyFormatter.formatCompactForCell(summary!!.expense)}",
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) Color(0xFFFECACA) else financeColors.expense,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }

            if (hasIncome || hasExpense) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(top = 1.dp),
                ) {
                    if (hasIncome) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFF6EE7B7) else financeColors.income),
                        )
                    }
                    if (hasExpense) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFFFCA5A5) else financeColors.expense),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDayHeader(
    selectedDate: CalendarDate,
    daySummary: DaySummary?,
    currency: CurrencyOption,
    onAddForDate: () -> Unit,
) {
    val financeColors = LocalFinanceColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = selectedDate.formatFrenchLong(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (daySummary != null && daySummary.count > 0) {
                val netColor = if (daySummary.net >= 0.0) financeColors.income else financeColors.expense
                Text(
                    text = "${stringResource(R.string.label_day_net)} : ${MoneyFormatter.formatSigned(daySummary.net, currency)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = netColor,
                )
            }
        }

        Surface(
            onClick = onAddForDate,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("day_add_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.action_add),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
