package kz.example.mid_pm.presentation.transactions

import kz.example.mid_pm.data.model.CategoryEntity
import kz.example.mid_pm.data.model.TransactionEntity
import kz.example.mid_pm.data.model.TransactionType

data class TransactionListUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: Map<Long, CategoryEntity> = emptyMap(),
    val isLoading: Boolean = true,
    val filterType: TransactionType? = null
)

data class AddTransactionUiState(
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryId: Long = -1L,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val categories: List<CategoryEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isEditMode: Boolean = false
)

