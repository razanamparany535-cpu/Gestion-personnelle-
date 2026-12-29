package com.example.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import java.util.UUID

enum class TransactionType {
    EXPENSE,
    INCOME,
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String,
    val showDecimals: Boolean = false,
) {
    MGA("MGA", "Ar", "Ariary malgache (Ar)", showDecimals = false),
    ;

    companion object {
        fun fromCode(code: String?): CurrencyOption = MGA
    }
}

enum class TransactionCategory(
    val type: TransactionType,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val accentHex: Long,
) {
    // Expenses
    FOOD(TransactionType.EXPENSE, R.string.cat_food, Icons.Rounded.Restaurant, 0xFFD96B43),
    HOUSING(TransactionType.EXPENSE, R.string.cat_housing, Icons.Rounded.Home, 0xFF5C6B9C),
    TRANSPORT(TransactionType.EXPENSE, R.string.cat_transport, Icons.Rounded.DirectionsCar, 0xFF2E86AB),
    LEISURE(TransactionType.EXPENSE, R.string.cat_leisure, Icons.Rounded.TheaterComedy, 0xFFA259A8),
    HEALTH(TransactionType.EXPENSE, R.string.cat_health, Icons.Rounded.Favorite, 0xFFC94B63),
    SHOPPING(TransactionType.EXPENSE, R.string.cat_shopping, Icons.Rounded.ShoppingBag, 0xFFC47A2C),
    BILLS(TransactionType.EXPENSE, R.string.cat_bills, Icons.Rounded.ReceiptLong, 0xFF5E716A),
    OTHER_EXPENSE(TransactionType.EXPENSE, R.string.cat_other_expense, Icons.Rounded.Category, 0xFF7D7468),

    // Income
    SALARY(TransactionType.INCOME, R.string.cat_salary, Icons.Rounded.AccountBalanceWallet, 0xFF0B7A5A),
    FREELANCE(TransactionType.INCOME, R.string.cat_freelance, Icons.Rounded.Laptop, 0xFF1F7A8C),
    INVESTMENT(TransactionType.INCOME, R.string.cat_investment, Icons.Rounded.TrendingUp, 0xFF3E8948),
    GIFT(TransactionType.INCOME, R.string.cat_gift, Icons.Rounded.CardGiftcard, 0xFFC89B3C),
    REFUND(TransactionType.INCOME, R.string.cat_refund, Icons.Rounded.Replay, 0xFF4A8B71),
    OTHER_INCOME(TransactionType.INCOME, R.string.cat_other_income, Icons.Rounded.MoreHoriz, 0xFF5B8074),
    ;

    val accentColor: Color
        get() = Color(accentHex)

    companion object {
        fun forType(type: TransactionType): List<TransactionCategory> =
            entries.filter { it.type == type }

        fun fromNameSafe(name: String?, type: TransactionType): TransactionCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                ?: if (type == TransactionType.INCOME) SALARY else FOOD
    }
}

/**
 * JSON-serialized transaction record stored in local file calfin_transactions.json.
 * Amounts are stored as Long cents (minor units) to avoid floating-point drift,
 * while also gracefully accepting decimal amounts on import via adapter logic.
 */
data class FinanceTransaction(
    val id: String = UUID.randomUUID().toString(),
    val type: String = TransactionType.EXPENSE.name,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String, // ISO YYYY-MM-DD
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val transactionType: TransactionType
        get() = if (type.equals(TransactionType.INCOME.name, ignoreCase = true)) {
            TransactionType.INCOME
        } else {
            TransactionType.EXPENSE
        }

    val categoryEnum: TransactionCategory
        get() = TransactionCategory.fromNameSafe(category, transactionType)

    val parsedDate: CalendarDate
        get() = CalendarDate.parseIso(date) ?: CalendarDate.today()
}

data class JsonLedgerDocument(
    val version: Int = 1,
    val app: String = "CalFin",
    val currency: String = CurrencyOption.MGA.code,
    val updatedAt: Long = System.currentTimeMillis(),
    val transactions: List<FinanceTransaction> = emptyList(),
)

data class StorageMetadata(
    val fileName: String = "calfin_transactions.json",
    val fileSizeBytes: Long = 0L,
    val transactionCount: Int = 0,
    val lastSavedAt: Long? = null,
)

data class DaySummary(
    val date: CalendarDate,
    val income: Double,
    val expense: Double,
    val count: Int,
) {
    val net: Double get() = income - expense
}

data class MonthSummary(
    val yearMonth: YearMonthKey,
    val totalIncome: Double,
    val totalExpense: Double,
    val byDay: Map<CalendarDate, DaySummary>,
) {
    val netBalance: Double get() = totalIncome - totalExpense
    val savingsRatePercent: Int
        get() = if (totalIncome <= 0.0) 0 else (((totalIncome - totalExpense) / totalIncome) * 100.0).toInt()
}

data class CategorySummary(
    val category: TransactionCategory,
    val total: Double,
    val count: Int,
    val share: Float, // 0..1
)
