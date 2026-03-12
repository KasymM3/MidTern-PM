package kz.example.mid_pm.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kz.example.mid_pm.data.model.TransactionType
import kz.example.mid_pm.data.repository.CategoryRepository
import kz.example.mid_pm.data.repository.TransactionRepository

class TransactionListViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // Отдельный поток для фильтра — combine реагирует мгновенно при смене чипа
    private val _filterType = MutableStateFlow<TransactionType?>(null)

    val uiState: StateFlow<TransactionListUiState> = combine(
        transactionRepository.getAllTransactions(),
        categoryRepository.getAllCategories(),
        _filterType
    ) { transactions, categories, selectedFilter ->
        val catMap = categories.associateBy { it.id }
        val filtered = if (selectedFilter != null)
            transactions.filter { it.type == selectedFilter }
        else
            transactions
        TransactionListUiState(
            transactions = filtered,
            categories = catMap,
            isLoading = false,
            filterType = selectedFilter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionListUiState(isLoading = true)
    )

    fun setFilter(type: TransactionType?) {
        _filterType.value = type
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransactionById(id)
        }
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return TransactionListViewModel(transactionRepository, categoryRepository) as T
        }
    }
}

