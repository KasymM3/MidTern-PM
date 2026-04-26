package kz.example.mid_pm.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Dashboard : Screen("dashboard")
    object TransactionList : Screen("transactions")
    object AddTransaction : Screen("add_transaction?transactionId={transactionId}") {
        fun createRoute(transactionId: Long = -1L) = "add_transaction?transactionId=$transactionId"
    }
    object CategoryList : Screen("categories")
    object AddCategory : Screen("add_category?categoryId={categoryId}") {
        fun createRoute(categoryId: Long = -1L) = "add_category?categoryId=$categoryId"
    }
    object Export : Screen("export")
    object MonthlySummary : Screen("monthly_summary")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Обзор", Icons.Filled.Home),
    BottomNavItem(Screen.TransactionList, "Транзакции", Icons.AutoMirrored.Filled.List),
    BottomNavItem(Screen.CategoryList, "Категории", Icons.Filled.Star)
)


