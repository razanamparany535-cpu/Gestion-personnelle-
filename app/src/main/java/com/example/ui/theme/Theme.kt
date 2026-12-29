package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val gold: Color,
    val cardBorder: Color,
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceColors(
        income = IncomeEmerald,
        incomeContainer = IncomeContainer,
        onIncomeContainer = OnIncomeContainer,
        expense = ExpenseCoral,
        expenseContainer = ExpenseContainer,
        onExpenseContainer = OnExpenseContainer,
        heroStart = ForestPrimary,
        heroEnd = ForestDeep,
        gold = GoldAccent,
        cardBorder = OutlineWarm,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestContainer,
    onPrimaryContainer = OnForestContainer,
    secondary = IncomeEmerald,
    onSecondary = Color.White,
    secondaryContainer = IncomeContainer,
    onSecondaryContainer = OnIncomeContainer,
    tertiary = ExpenseCoral,
    onTertiary = Color.White,
    tertiaryContainer = ExpenseContainer,
    onTertiaryContainer = OnExpenseContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceWhite,
    surfaceContainer = SurfaceSubtle,
    surfaceContainerHigh = SurfaceHigh,
    outline = OutlineStrong,
    outlineVariant = OutlineWarm,
    error = ExpenseCoral,
    onError = Color.White,
    errorContainer = ExpenseContainer,
    onErrorContainer = OnExpenseContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestDarkPrimary,
    onPrimary = ForestDarkOnPrimary,
    primaryContainer = ForestDarkContainer,
    onPrimaryContainer = ForestDarkOnContainer,
    secondary = IncomeDark,
    onSecondary = ForestDarkOnPrimary,
    secondaryContainer = IncomeDarkContainer,
    onSecondaryContainer = OnIncomeDarkContainer,
    tertiary = ExpenseDark,
    onTertiary = Color(0xFF45140E),
    tertiaryContainer = ExpenseDarkContainer,
    onTertiaryContainer = OnExpenseDarkContainer,
    background = NightBackground,
    onBackground = NightInkPrimary,
    surface = NightSurface,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSurfaceSubtle,
    onSurfaceVariant = NightInkSecondary,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceSubtle,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutline,
    error = ExpenseDark,
    onError = Color(0xFF45140E),
    errorContainer = ExpenseDarkContainer,
    onErrorContainer = OnExpenseDarkContainer,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CalFinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financeColors = if (darkTheme) {
        FinanceColors(
            income = IncomeDark,
            incomeContainer = IncomeDarkContainer,
            onIncomeContainer = OnIncomeDarkContainer,
            expense = ExpenseDark,
            expenseContainer = ExpenseDarkContainer,
            onExpenseContainer = OnExpenseDarkContainer,
            heroStart = Color(0xFF164A35),
            heroEnd = Color(0xFF0B291C),
            gold = Color(0xFFE5BA5D),
            cardBorder = NightOutline,
        )
    } else {
        FinanceColors(
            income = IncomeEmerald,
            incomeContainer = IncomeContainer,
            onIncomeContainer = OnIncomeContainer,
            expense = ExpenseCoral,
            expenseContainer = ExpenseContainer,
            onExpenseContainer = OnExpenseContainer,
            heroStart = ForestPrimaryLight,
            heroEnd = ForestDeep,
            gold = GoldAccent,
            cardBorder = OutlineWarm,
        )
    }

    CompositionLocalProvider(LocalFinanceColors provides financeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
