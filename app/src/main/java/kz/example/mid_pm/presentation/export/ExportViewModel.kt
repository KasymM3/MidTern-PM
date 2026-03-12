package kz.example.mid_pm.presentation.export

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kz.example.mid_pm.data.csv.CsvExporter
import kz.example.mid_pm.data.repository.CategoryRepository
import kz.example.mid_pm.data.repository.TransactionRepository

data class ExportUiState(
    val isExporting: Boolean = false,
    val exportSuccess: Boolean = false,
    val exportError: String? = null,
    val totalTransactions: Int = 0
)

class ExportViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val csvExporter: CsvExporter
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportUiState())
    val uiState: StateFlow<ExportUiState> = _uiState.asStateFlow()

    // Одноразовое событие: Intent передаётся в UI для запуска через Activity
    private val _shareIntent = MutableSharedFlow<Intent>()
    val shareIntent: SharedFlow<Intent> = _shareIntent.asSharedFlow()

    init {
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { txList ->
                _uiState.update { it.copy(totalTransactions = txList.size) }
            }
        }
    }

    fun exportCsv() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, exportError = null, exportSuccess = false) }
            try {
                val transactions = transactionRepository.getAllTransactionsSync()
                if (transactions.isEmpty()) {
                    _uiState.update { it.copy(isExporting = false, exportError = "Нет транзакций для экспорта") }
                    return@launch
                }
                val categories = categoryRepository.getAllCategories().first().associateBy { it.id }
                val uri = csvExporter.exportToFile(transactions, categories)
                val intent = csvExporter.buildShareIntent(uri)
                _uiState.update { it.copy(isExporting = false, exportSuccess = true) }
                // Отправляем Intent в UI — запускается из Activity контекста
                _shareIntent.emit(intent)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isExporting = false, exportError = "Ошибка экспорта: ${e.localizedMessage}")
                }
            }
        }
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository,
        private val csvExporter: CsvExporter
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return ExportViewModel(transactionRepository, categoryRepository, csvExporter) as T
        }
    }
}
