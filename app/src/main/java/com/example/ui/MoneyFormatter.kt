package com.example.ui

import com.example.model.CurrencyOption
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object MoneyFormatter {

    fun format(
        amount: Double,
        currency: CurrencyOption,
        showSign: Boolean = false,
        isExpense: Boolean = false,
    ): String {
        val formatter = NumberFormat.getNumberInstance(Locale.FRANCE).apply {
            val decimals = if (currency.showDecimals) 2 else 0
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        val absValue = abs(amount)
        val number = formatter.format(absValue)
        val prefix = when {
            showSign && amount > 0.0 -> "+"
            showSign && amount < 0.0 -> "−"
            isExpense && absValue > 0.0 -> "−"
            else -> ""
        }
        return "$prefix$number ${currency.symbol}"
    }

    fun formatSigned(amount: Double, currency: CurrencyOption): String {
        val formatter = NumberFormat.getNumberInstance(Locale.FRANCE).apply {
            val decimals = if (currency.showDecimals) 2 else 0
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        val prefix = when {
            amount > 0.004 -> "+"
            amount < -0.004 -> "−"
            else -> ""
        }
        return "$prefix${formatter.format(abs(amount))} ${currency.symbol}"
    }

    fun formatCompactForCell(amount: Double): String {
        val a = abs(amount)
        return when {
            a >= 10_000.0 -> String.format(Locale.FRANCE, "%.0fk", a / 1000.0)
            a >= 1_000.0 -> {
                val k = a / 1000.0
                if (k % 1.0 < 0.05) String.format(Locale.FRANCE, "%.0fk", k)
                else String.format(Locale.FRANCE, "%.1fk", k)
            }
            a >= 100.0 -> String.format(Locale.FRANCE, "%.0f", a)
            a == kotlin.math.floor(a) -> String.format(Locale.FRANCE, "%.0f", a)
            else -> String.format(Locale.FRANCE, "%.1f", a)
        }
    }

    fun formatFileSize(bytes: Long): String = when {
        bytes < 1024L -> "$bytes o"
        bytes < 1024L * 1024L -> String.format(Locale.FRANCE, "%.1f Ko", bytes / 1024.0)
        else -> String.format(Locale.FRANCE, "%.2f Mo", bytes / (1024.0 * 1024.0))
    }

    fun formatTimestamp(millis: Long?): String {
        if (millis == null) return "Aucune"
        val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRANCE)
        return sdf.format(Date(millis))
    }
}
