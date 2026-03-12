package kz.example.mid_pm.data.csv

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kz.example.mid_pm.data.model.CategoryEntity
import kz.example.mid_pm.data.model.TransactionEntity
import kz.example.mid_pm.data.model.TransactionType
import java.io.File
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CsvExporter(private val context: Context) {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    fun exportToFile(
        transactions: List<TransactionEntity>,
        categories: Map<Long, CategoryEntity>
    ): Uri {
        // CSV с BOM — открывается на телефоне (WPS, Google Sheets, Files) и на ПК (Excel)
        val fileName = "budget_${System.currentTimeMillis()}.csv"
        val file = File(context.cacheDir, fileName)

        OutputStreamWriter(file.outputStream(), Charsets.UTF_8).use { w ->
            // UTF-8 BOM — Excel и мобильные приложения распознают кириллицу
            w.write("\uFEFF")
            // Заголовок
            w.write("Дата,Тип,Категория,Сумма,Заметка\n")

            transactions.sortedByDescending { it.date }.forEach { tx ->
                val date     = dateFormat.format(Date(tx.date))
                val type     = if (tx.type == TransactionType.INCOME) "Доход" else "Расход"
                val category = escape(categories[tx.categoryId]?.name ?: "Неизвестно")
                // Сумма: целое число без .00 если нет дробной части
                val amount   = if (tx.amount % 1.0 == 0.0)
                    tx.amount.toLong().toString()
                else
                    "%.2f".format(tx.amount)
                // Заметка: пустую строку явно оборачиваем в "" чтобы Excel не ставил 0
                val note     = if (tx.note.isBlank()) "\"\"" else escape(tx.note)
                w.write("$date,$type,$category,$amount,$note\n")
            }
        }

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    }

    // RFC 4180: поля с запятой, кавычкой или переносом — в двойных кавычках
    private fun escape(value: String): String {
        val trimmed = value.trim()
        return if (trimmed.contains(',') || trimmed.contains('"') ||
                   trimmed.contains('\n') || trimmed.contains('\r')) {
            "\"${trimmed.replace("\"", "\"\"")}\""
        } else trimmed
    }

    fun buildShareIntent(uri: Uri): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Экспорт бюджета")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
