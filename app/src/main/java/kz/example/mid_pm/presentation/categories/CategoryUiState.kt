package kz.example.mid_pm.presentation.categories

import kz.example.mid_pm.data.model.CategoryEntity

data class CategoryUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val categorySpend: Map<Long, Double> = emptyMap(),
    val isLoading: Boolean = true,
    val isSaved: Boolean = false,
    val error: String? = null,
    // for add/edit form
    val formName: String = "",
    val formColorHex: String = "#4CAF50",
    val formMonthlyLimit: String = "",
    val isEditMode: Boolean = false
)

