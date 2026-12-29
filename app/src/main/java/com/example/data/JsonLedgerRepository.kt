package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.CalendarDate
import com.example.model.CurrencyOption
import com.example.model.FinanceTransaction
import com.example.model.JsonLedgerDocument
import com.example.model.StorageMetadata
import com.example.model.TransactionCategory
import com.example.model.TransactionType
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class JsonLedgerRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val documentAdapter = moshi.adapter(JsonLedgerDocument::class.java).indent("  ")
    private val listType = Types.newParameterizedType(List::class.java, FinanceTransaction::class.java)
    private val listAdapter = moshi.adapter<List<FinanceTransaction>>(listType)

    private val ledgerFile: File
        get() = File(context.filesDir, FILE_NAME)

    suspend fun loadDocument(): Pair<JsonLedgerDocument, StorageMetadata> = withContext(Dispatchers.IO) {
        val file = ledgerFile
        if (!file.exists()) {
            val initial = JsonLedgerDocument(updatedAt = System.currentTimeMillis())
            persistDocument(initial)
            return@withContext initial to buildMetadata(initial, file)
        }

        val parsed = runCatching {
            val raw = file.readText(Charsets.UTF_8)
            documentAdapter.fromJson(raw)
        }.getOrNull()

        val doc = parsed?.let { sanitizeDocument(it) } ?: JsonLedgerDocument(updatedAt = System.currentTimeMillis())
        if (parsed == null) {
            persistDocument(doc)
        }
        doc to buildMetadata(doc, file)
    }

    suspend fun saveDocument(document: JsonLedgerDocument): StorageMetadata = withContext(Dispatchers.IO) {
        val stamped = document.copy(
            version = CURRENT_VERSION,
            updatedAt = System.currentTimeMillis(),
            transactions = document.transactions.sortedWith(
                compareByDescending<FinanceTransaction> { it.date }
                    .thenByDescending { it.createdAt },
            ),
        )
        persistDocument(stamped)
        buildMetadata(stamped, ledgerFile)
    }

    suspend fun serializePrettyJson(document: JsonLedgerDocument): String = withContext(Dispatchers.IO) {
        documentAdapter.toJson(document)
    }

    suspend fun exportToUri(uri: Uri, document: JsonLedgerDocument): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = documentAdapter.toJson(document)
            val stream = context.contentResolver.openOutputStream(uri)
                ?: error("Output stream unavailable")
            stream.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            }
        }
    }

    suspend fun parseImportFromUri(uri: Uri): Result<JsonLedgerDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openInputStream(uri)
                ?: error("Input stream unavailable")
            val raw = stream.use { it.bufferedReader(Charsets.UTF_8).readText() }.trim()
            if (raw.isEmpty()) error("Empty JSON file")

            val parsedDoc = if (raw.startsWith("[")) {
                val list = listAdapter.fromJson(raw) ?: error("Invalid JSON array")
                JsonLedgerDocument(transactions = list)
            } else {
                documentAdapter.fromJson(raw) ?: error("Invalid JSON object")
            }
            sanitizeDocument(parsedDoc)
        }
    }

    private fun persistDocument(document: JsonLedgerDocument) {
        val target = ledgerFile
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "$FILE_NAME.tmp")
        val json = documentAdapter.toJson(document)
        temp.writeText(json, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            target.writeText(json, Charsets.UTF_8)
            temp.delete()
        }
    }

    private fun sanitizeDocument(doc: JsonLedgerDocument): JsonLedgerDocument {
        val currency = CurrencyOption.fromCode(doc.currency).code
        val cleanTransactions = doc.transactions.mapNotNull { tx ->
            if (tx.amount <= 0.0 || tx.amount.isNaN() || tx.amount.isInfinite()) return@mapNotNull null
            val type = if (tx.type.equals(TransactionType.INCOME.name, ignoreCase = true)) {
                TransactionType.INCOME
            } else {
                TransactionType.EXPENSE
            }
            val safeDate = CalendarDate.parseIso(tx.date) ?: return@mapNotNull null
            val safeTitle = tx.title.trim().ifBlank { return@mapNotNull null }
            tx.copy(
                id = tx.id.ifBlank { UUID.randomUUID().toString() },
                type = type.name,
                title = safeTitle,
                category = TransactionCategory.fromNameSafe(tx.category, type).name,
                date = safeDate.toIsoString(),
                note = tx.note.trim(),
            )
        }
        return doc.copy(
            version = CURRENT_VERSION,
            app = "CalFin",
            currency = currency,
            transactions = cleanTransactions,
        )
    }

    private fun buildMetadata(doc: JsonLedgerDocument, file: File): StorageMetadata = StorageMetadata(
        fileName = FILE_NAME,
        fileSizeBytes = if (file.exists()) file.length() else 0L,
        transactionCount = doc.transactions.size,
        lastSavedAt = if (doc.updatedAt > 0L) doc.updatedAt else null,
    )

    companion object {
        const val FILE_NAME = "calfin_transactions.json"
        private const val CURRENT_VERSION = 1
    }
}
