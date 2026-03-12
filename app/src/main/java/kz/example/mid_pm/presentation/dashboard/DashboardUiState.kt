package kz.example.mid_pm.presentation.dashboard

import kz.example.mid_pm.data.model.CategoryEntity
import kz.example.mid_pm.data.model.TransactionEntity

data class CategorySummary(
    val category: CategoryEntity,
    val total: Double,
    val percentage: Float,        // % от всех расходов
    val limitPercentage: Float?,  // % использования лимита
    val transactionCount: Int = 0
)

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val avgDailyExpense: Double = 0.0,
    val totalTransactionCount: Int = 0,
    val topExpenseCategories: List<CategorySummary> = emptyList(),
    val allExpenseCategories: List<CategorySummary> = emptyList(), // все категории для Summary
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val categories: Map<Long, CategoryEntity> = emptyMap(),
    val isLoading: Boolean = true,
    val selectedMonth: Int = 0,
    val selectedYear: Int = 0
)
