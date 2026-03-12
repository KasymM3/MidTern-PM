package kz.example.mid_pm.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kz.example.mid_pm.data.model.TransactionType
import kz.example.mid_pm.data.repository.CategoryRepository
import kz.example.mid_pm.data.repository.TransactionRepository
import java.util.Calendar

class DashboardViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // Отдельный поток для выбранного месяца — combine реагирует мгновенно
    private val _selectedPeriod = MutableStateFlow(
        Calendar.getInstance().let { it.get(Calendar.MONTH) to it.get(Calendar.YEAR) }
    )

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.getAllTransactions(),
        categoryRepository.getAllCategories(),
        _selectedPeriod
    ) { transactions, categories, (month, year) ->
        val catMap = categories.associateBy { it.id }

        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startDate = cal.timeInMillis
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, daysInMonth)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endDate = cal.timeInMillis

        val monthTx = transactions.filter { it.date in startDate..endDate }
        val income  = monthTx.filter { it.type == TransactionType.INCOME  }.sumOf { it.amount }
        val expense = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

        // Среднедневные расходы (только по дням где были расходы)
        val daysWithExpense = monthTx
            .filter { it.type == TransactionType.EXPENSE }
            .map { tx ->
                val c = Calendar.getInstance().apply { timeInMillis = tx.date }
                c.get(Calendar.DAY_OF_MONTH)
            }.toSet().size
        val avgDaily = if (daysWithExpense > 0) expense / daysWithExpense else 0.0

        // Разбивка расходов по категориям
        val expenseByCategory = monthTx
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }

        val allCategories = expenseByCategory.entries
            .sortedByDescending { (_, list) -> list.sumOf { it.amount } }
            .mapNotNull { (catId, txList) ->
                val cat = catMap[catId] ?: return@mapNotNull null
                val total = txList.sumOf { it.amount }
                CategorySummary(
                    category = cat,
                    total = total,
                    percentage = if (expense > 0) (total / expense * 100).toFloat() else 0f,
                    limitPercentage = cat.monthlyLimit?.let { lim ->
                        if (lim > 0) (total / lim * 100).toFloat() else null
                    },
                    transactionCount = txList.size
                )
            }

        DashboardUiState(
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense,
            avgDailyExpense = avgDaily,
            totalTransactionCount = monthTx.size,
            topExpenseCategories = allCategories.take(5),
            allExpenseCategories = allCategories,
            recentTransactions = monthTx.sortedByDescending { it.date }.take(5),
            categories = catMap,
            isLoading = false,
            selectedMonth = month,
            selectedYear = year
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            selectedMonth = Calendar.getInstance().get(Calendar.MONTH),
            selectedYear  = Calendar.getInstance().get(Calendar.YEAR)
        )
    )

    fun previousMonth() {
        val (month, year) = _selectedPeriod.value
        val cal = Calendar.getInstance().apply { set(year, month, 1) }
        cal.add(Calendar.MONTH, -1)
        _selectedPeriod.value = cal.get(Calendar.MONTH) to cal.get(Calendar.YEAR)
    }

    fun nextMonth() {
        val (month, year) = _selectedPeriod.value
        val cal = Calendar.getInstance().apply { set(year, month, 1) }
        cal.add(Calendar.MONTH, 1)
        _selectedPeriod.value = cal.get(Calendar.MONTH) to cal.get(Calendar.YEAR)
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(transactionRepository, categoryRepository) as T
        }
    }
}
