package kz.example.mid_pm.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kz.example.mid_pm.data.model.TransactionEntity
import kz.example.mid_pm.data.model.TransactionType
import kz.example.mid_pm.data.repository.CategoryRepository
import kz.example.mid_pm.data.repository.TransactionRepository

class AddTransactionViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.getAllCategories().first().let { cats ->
                _uiState.update { it.copy(categories = cats, categoryId = cats.firstOrNull()?.id ?: -1L) }
            }
            if (transactionId != -1L) {
                val allTx = transactionRepository.getAllTransactions().first()
                allTx.find { it.id == transactionId }?.let { tx ->
                    _uiState.update {
                        it.copy(
                            amount = tx.amount.toString(),
                            type = tx.type,
                            categoryId = tx.categoryId,
                            date = tx.date,
                            note = tx.note,
                            isEditMode = true
                        )
                    }
                }
            }
        }
    }

    fun onAmountChange(value: String) { _uiState.update { it.copy(amount = value, error = null) } }
    fun onTypeChange(value: TransactionType) { _uiState.update { it.copy(type = value) } }
    fun onCategoryChange(id: Long) { _uiState.update { it.copy(categoryId = id) } }
    fun onDateChange(date: Long) { _uiState.update { it.copy(date = date) } }
    fun onNoteChange(value: String) { _uiState.update { it.copy(note = value) } }

    fun saveTransaction() {
        val state = _uiState.value
        val amount = state.amount.replace(",", ".").toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(error = "Введите корректную сумму") }
            return
        }
        if (state.categoryId == -1L) {
            _uiState.update { it.copy(error = "Выберите категорию") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val entity = TransactionEntity(
                id = if (transactionId != -1L) transactionId else 0,
                amount = amount,
                categoryId = state.categoryId,
                date = state.date,
                note = state.note,
                type = state.type
            )
            if (transactionId != -1L) {
                transactionRepository.updateTransaction(entity)
            } else {
                transactionRepository.insertTransaction(entity)
            }
            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionId: Long
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return AddTransactionViewModel(transactionRepository, categoryRepository, transactionId) as T
        }
    }
}

