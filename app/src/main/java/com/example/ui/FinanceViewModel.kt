package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.JsonLedgerRepository
import com.example.model.CalendarDate
import com.example.model.CategorySummary
import com.example.model.CurrencyOption
import com.example.model.DaySummary
import com.example.model.FinanceTransaction
import com.example.model.JsonLedgerDocument
import com.example.model.MonthSummary
import com.example.model.StorageMetadata
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.example.model.YearMonthKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab(val labelRes: Int) {
    CALENDAR(R.string.nav_calendar),
    OVERVIEW(R.string.nav_overview),
    DATA(R.string.nav_data),
}

enum class SearchFilter {
    ALL,
    EXPENSE,
    INCOME,
}

data class CalFinUiState(
    val isLoading: Boolean = true,
    val activeTab: AppTab = AppTab.CALENDAR,
    val displayedMonth: YearMonthKey = YearMonthKey.current(),
    val selectedDate: CalendarDate = CalendarDate.today(),
    val currency: CurrencyOption = CurrencyOption.MGA,
    val transactions: List<FinanceTransaction> = emptyList(),
    val monthSummary: MonthSummary = MonthSummary(
        yearMonth = YearMonthKey.current(),
        totalIncome = 0.0,
        totalExpense = 0.0,
        byDay = emptyMap(),
    ),
    val selectedDayTransactions: List<FinanceTransaction> = emptyList(),
    val overviewType: TransactionType = TransactionType.EXPENSE,
    val categoryBreakdown: List<CategorySummary> = emptyList(),
    val searchQuery: String = "",
    val searchFilter: SearchFilter = SearchFilter.ALL,
    val filteredTransactions: List<FinanceTransaction> = emptyList(),
    val storageMetadata: StorageMetadata = StorageMetadata(),
    val jsonPreviewText: String? = null,
    val editorSheetState: EditorSheetState? = null,
)

data class EditorSheetState(
    val editingId: String? = null,
    val initialType: TransactionType = TransactionType.EXPENSE,
    val initialTitle: String = "",
    val initialAmountText: String = "",
    val initialCategory: TransactionCategory = TransactionCategory.FOOD,
    val initialDate: CalendarDate = CalendarDate.today(),
    val initialNote: String = "",
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JsonLedgerRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CalFinUiState())
    val uiState: StateFlow<CalFinUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var currentDoc = JsonLedgerDocument()

    init {
        loadFromDisk()
    }

    private fun loadFromDisk() {
        viewModelScope.launch {
            val (doc, metadata) = repository.loadDocument()
            currentDoc = doc
            recomputeState(
                transactions = doc.transactions,
                currency = CurrencyOption.fromCode(doc.currency),
                metadata = metadata,
                isLoading = false,
            )
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectDate(date: CalendarDate) {
        _uiState.update { current ->
            val updated = current.copy(
                selectedDate = date,
                displayedMonth = date.yearMonth,
            )
            deriveSummaries(updated)
        }
    }

    fun shiftMonth(delta: Int) {
        _uiState.update { current ->
            val targetMonth = current.displayedMonth.plusMonths(delta)
            val clampedDay = minOf(current.selectedDate.day, targetMonth.daysInMonth())
            val nextSelected = if (targetMonth == YearMonthKey.current()) {
                CalendarDate.today()
            } else {
                CalendarDate(targetMonth.year, targetMonth.month, clampedDay)
            }
            deriveSummaries(
                current.copy(
                    displayedMonth = targetMonth,
                    selectedDate = nextSelected,
                ),
            )
        }
    }

    fun goToToday() {
        val today = CalendarDate.today()
        _uiState.update { current ->
            deriveSummaries(
                current.copy(
                    displayedMonth = today.yearMonth,
                    selectedDate = today,
                ),
            )
        }
    }

    fun setOverviewType(type: TransactionType) {
        _uiState.update { current ->
            deriveSummaries(current.copy(overviewType = type))
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { current ->
            deriveSummaries(current.copy(searchQuery = query))
        }
    }

    fun setSearchFilter(filter: SearchFilter) {
        _uiState.update { current ->
            deriveSummaries(current.copy(searchFilter = filter))
        }
    }

    fun openAddEditor(defaultDate: CalendarDate? = null, defaultType: TransactionType = TransactionType.EXPENSE) {
        val date = defaultDate ?: _uiState.value.selectedDate
        _uiState.update {
            it.copy(
                editorSheetState = EditorSheetState(
                    initialType = defaultType,
                    initialCategory = if (defaultType == TransactionType.INCOME) {
                        TransactionCategory.SALARY
                    } else {
                        TransactionCategory.FOOD
                    },
                    initialDate = date,
                ),
            )
        }
    }

    fun openEditEditor(tx: FinanceTransaction) {
        val amountFormatted = if (tx.amount % 1.0 == 0.0) {
            tx.amount.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", tx.amount).replace('.', ',')
        }
        _uiState.update {
            it.copy(
                editorSheetState = EditorSheetState(
                    editingId = tx.id,
                    initialType = tx.transactionType,
                    initialTitle = tx.title,
                    initialAmountText = amountFormatted,
                    initialCategory = tx.categoryEnum,
                    initialDate = tx.parsedDate,
                    initialNote = tx.note,
                ),
            )
        }
    }

    fun closeEditor() {
        _uiState.update { it.copy(editorSheetState = null) }
    }

    fun saveTransaction(
        editingId: String?,
        type: TransactionType,
        title: String,
        amount: Double,
        category: TransactionCategory,
        date: CalendarDate,
        note: String,
    ) {
        viewModelScope.launch {
            val cleanTitle = title.trim()
            val cleanNote = note.trim()
            val existingList = currentDoc.transactions.toMutableList()
            if (editingId == null) {
                existingList.add(
                    FinanceTransaction(
                        id = UUID.randomUUID().toString(),
                        type = type.name,
                        title = cleanTitle,
                        amount = amount,
                        category = category.name,
                        date = date.toIsoString(),
                        note = cleanNote,
                        createdAt = System.currentTimeMillis(),
                    ),
                )
            } else {
                val idx = existingList.indexOfFirst { it.id == editingId }
                if (idx >= 0) {
                    val prev = existingList[idx]
                    existingList[idx] = prev.copy(
                        type = type.name,
                        title = cleanTitle,
                        amount = amount,
                        category = category.name,
                        date = date.toIsoString(),
                        note = cleanNote,
                    )
                }
            }

            val updatedDoc = currentDoc.copy(transactions = existingList)
            val metadata = repository.saveDocument(updatedDoc)
            currentDoc = updatedDoc.copy(updatedAt = metadata.lastSavedAt ?: System.currentTimeMillis())

            _uiState.update { current ->
                deriveSummaries(
                    current.copy(
                        transactions = currentDoc.transactions,
                        selectedDate = date,
                        displayedMonth = date.yearMonth,
                        storageMetadata = metadata,
                        editorSheetState = null,
                    ),
                )
            }
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_saved))
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            val updatedList = currentDoc.transactions.filterNot { it.id == id }
            val updatedDoc = currentDoc.copy(transactions = updatedList)
            val metadata = repository.saveDocument(updatedDoc)
            currentDoc = updatedDoc.copy(updatedAt = metadata.lastSavedAt ?: System.currentTimeMillis())
            _uiState.update { current ->
                deriveSummaries(
                    current.copy(
                        transactions = currentDoc.transactions,
                        storageMetadata = metadata,
                        editorSheetState = null,
                    ),
                )
            }
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_deleted))
        }
    }

    fun exportJson(uri: Uri) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val result = repository.exportToUri(uri, currentDoc)
            if (result.isSuccess) {
                _messages.tryEmit(ctx.getString(R.string.msg_exported))
            } else {
                _messages.tryEmit(ctx.getString(R.string.msg_export_failed))
            }
        }
    }

    fun importJson(uri: Uri) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val result = repository.parseImportFromUri(uri)
            result.onSuccess { importedDoc ->
                val metadata = repository.saveDocument(importedDoc)
                currentDoc = importedDoc.copy(updatedAt = metadata.lastSavedAt ?: System.currentTimeMillis())
                recomputeState(
                    transactions = currentDoc.transactions,
                    currency = CurrencyOption.fromCode(currentDoc.currency),
                    metadata = metadata,
                    isLoading = false,
                )
                _messages.tryEmit(ctx.getString(R.string.msg_imported, importedDoc.transactions.size))
            }.onFailure {
                _messages.tryEmit(ctx.getString(R.string.msg_import_failed))
            }
        }
    }

    fun openJsonPreview() {
        viewModelScope.launch {
            val json = repository.serializePrettyJson(currentDoc)
            _uiState.update { it.copy(jsonPreviewText = json) }
        }
    }

    fun closeJsonPreview() {
        _uiState.update { it.copy(jsonPreviewText = null) }
    }

    fun resetAllData() {
        viewModelScope.launch {
            val emptyDoc = JsonLedgerDocument(
                currency = currentDoc.currency,
                transactions = emptyList(),
            )
            val metadata = repository.saveDocument(emptyDoc)
            currentDoc = emptyDoc.copy(updatedAt = metadata.lastSavedAt ?: System.currentTimeMillis())
            recomputeState(
                transactions = emptyList(),
                currency = CurrencyOption.fromCode(currentDoc.currency),
                metadata = metadata,
                isLoading = false,
            )
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_reset_done))
        }
    }

    private fun recomputeState(
        transactions: List<FinanceTransaction>,
        currency: CurrencyOption,
        metadata: StorageMetadata,
        isLoading: Boolean,
    ) {
        _uiState.update { current ->
            deriveSummaries(
                current.copy(
                    isLoading = isLoading,
                    currency = currency,
                    transactions = transactions,
                    storageMetadata = metadata,
                ),
            )
        }
    }

    private fun deriveSummaries(state: CalFinUiState): CalFinUiState {
        val monthPrefix = state.displayedMonth.toPrefix()
        val monthTransactions = state.transactions.filter { it.date.startsWith(monthPrefix) }

        val byDayMap = mutableMapOf<CalendarDate, DaySummary>()
        var totalIncome = 0.0
        var totalExpense = 0.0

        for (tx in monthTransactions) {
            val date = tx.parsedDate
            val prev = byDayMap[date] ?: DaySummary(date, 0.0, 0.0, 0)
            if (tx.transactionType == TransactionType.INCOME) {
                totalIncome += tx.amount
                byDayMap[date] = prev.copy(income = prev.income + tx.amount, count = prev.count + 1)
            } else {
                totalExpense += tx.amount
                byDayMap[date] = prev.copy(expense = prev.expense + tx.amount, count = prev.count + 1)
            }
        }

        val selectedIso = state.selectedDate.toIsoString()
        val dayTx = state.transactions
            .filter { it.date == selectedIso }
            .sortedByDescending { it.createdAt }

        val overviewTransactions = monthTransactions.filter { it.transactionType == state.overviewType }
        val overviewTotal = overviewTransactions.sumOf { it.amount }
        val breakdown = overviewTransactions
            .groupBy { it.categoryEnum }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                CategorySummary(
                    category = cat,
                    total = sum,
                    count = list.size,
                    share = if (overviewTotal > 0.0) (sum / overviewTotal).toFloat() else 0f,
                )
            }
            .sortedByDescending { it.total }

        val query = state.searchQuery.trim().lowercase()
        val ctx = getApplication<Application>()
        val filtered = state.transactions
            .filter { tx ->
                when (state.searchFilter) {
                    SearchFilter.ALL -> true
                    SearchFilter.EXPENSE -> tx.transactionType == TransactionType.EXPENSE
                    SearchFilter.INCOME -> tx.transactionType == TransactionType.INCOME
                }
            }
            .filter { tx ->
                if (query.isEmpty()) true
                else {
                    val catLabel = ctx.getString(tx.categoryEnum.labelRes).lowercase()
                    tx.title.lowercase().contains(query) ||
                        tx.note.lowercase().contains(query) ||
                        catLabel.contains(query) ||
                        tx.date.contains(query)
                }
            }
            .sortedWith(
                compareByDescending<FinanceTransaction> { it.date }
                    .thenByDescending { it.createdAt },
            )

        return state.copy(
            monthSummary = MonthSummary(
                yearMonth = state.displayedMonth,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                byDay = byDayMap,
            ),
            selectedDayTransactions = dayTx,
            categoryBreakdown = breakdown,
            filteredTransactions = filtered,
        )
    }
}
