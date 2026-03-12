package kz.example.mid_pm.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kz.example.mid_pm.data.model.CategoryEntity
import kz.example.mid_pm.data.model.TransactionType
import kz.example.mid_pm.data.repository.CategoryRepository
import kz.example.mid_pm.data.repository.TransactionRepository
import java.util.Calendar

class CategoryViewModel(
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                categoryRepository.getAllCategories(),
                transactionRepository.getAllTransactions()
            ) { categories, transactions ->
                val start = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                }.timeInMillis
                val end = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                    set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
                }.timeInMillis
                val spendMap = transactions
                    .filter { it.type == TransactionType.EXPENSE && it.date in start..end }
                    .groupBy { it.categoryId }
                    .mapValues { (_, list) -> list.sumOf { it.amount } }
                CategoryUiState(categories = categories, categorySpend = spendMap, isLoading = false)
            }.collect { _uiState.value = it }
        }
    }

    fun loadCategoryForEdit(categoryId: Long) {
        viewModelScope.launch {
            val cat = categoryRepository.getCategoryById(categoryId)
            if (cat != null) {
                _uiState.update {
                    it.copy(
                        formName = cat.name,
                        formColorHex = cat.colorHex,
                        formMonthlyLimit = cat.monthlyLimit?.toString() ?: "",
                        isEditMode = true,
                        isSaved = false,
                        error = null
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) { _uiState.update { it.copy(formName = value, error = null) } }
    fun onColorChange(value: String) { _uiState.update { it.copy(formColorHex = value) } }
    fun onLimitChange(value: String) { _uiState.update { it.copy(formMonthlyLimit = value) } }

    fun saveCategory(categoryId: Long = -1L) {
        val state = _uiState.value
        if (state.formName.isBlank()) {
            _uiState.update { it.copy(error = "Введите название категории") }
            return
        }
        val limit = if (state.formMonthlyLimit.isBlank()) null
        else state.formMonthlyLimit.replace(",", ".").toDoubleOrNull()

        viewModelScope.launch {
            val entity = CategoryEntity(
                id = if (categoryId != -1L) categoryId else 0,
                name = state.formName.trim(),
                iconName = "category",
                colorHex = state.formColorHex,
                monthlyLimit = limit
            )
            if (categoryId != -1L) {
                categoryRepository.updateCategory(entity)
            } else {
                categoryRepository.insertCategory(entity)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(category)
        }
    }

    fun resetForm() {
        _uiState.update {
            it.copy(
                formName = "",
                formColorHex = "#4CAF50",
                formMonthlyLimit = "",
                isEditMode = false,
                isSaved = false,
                error = null
            )
        }
    }

    class Factory(
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return CategoryViewModel(categoryRepository, transactionRepository) as T
        }
    }
}


