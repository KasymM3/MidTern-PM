package kz.example.mid_pm.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kz.example.mid_pm.BudgetTrackerApp
import kz.example.mid_pm.presentation.auth.AuthScreen
import kz.example.mid_pm.presentation.auth.AuthUiState
import kz.example.mid_pm.presentation.auth.AuthViewModel
import kz.example.mid_pm.presentation.categories.AddCategoryScreen
import kz.example.mid_pm.presentation.categories.CategoryListScreen
import kz.example.mid_pm.presentation.categories.CategoryViewModel
import kz.example.mid_pm.presentation.dashboard.DashboardScreen
import kz.example.mid_pm.presentation.dashboard.DashboardViewModel
import kz.example.mid_pm.presentation.dashboard.MonthlySummaryScreen
import kz.example.mid_pm.presentation.export.ExportScreen
import kz.example.mid_pm.presentation.export.ExportViewModel
import kz.example.mid_pm.presentation.transactions.AddTransactionScreen
import kz.example.mid_pm.presentation.transactions.AddTransactionViewModel
import kz.example.mid_pm.presentation.transactions.TransactionListScreen
import kz.example.mid_pm.presentation.transactions.TransactionListViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavGraph(app: BudgetTrackerApp) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Create AuthViewModel
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(app.authRepository)
    )

    val authUiState by authViewModel.authUiState.collectAsStateWithLifecycle()

    // Determine start destination based on auth state
    val startDestination = when (authUiState) {
        is AuthUiState.Authenticated -> Screen.Dashboard.route
        else -> Screen.Auth.route
    }

    val showBottomBar = bottomNavItems.any { it.screen.route == currentDestination?.route } &&
                        authUiState is AuthUiState.Authenticated

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    viewModel = authViewModel,
                    onAuthenticationSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                val vm: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.Factory(app.transactionRepository, app.categoryRepository)
                )
                DashboardScreen(
                    viewModel = vm,
                    onNavigateToExport = { navController.navigate(Screen.Export.route) },
                    onNavigateToAddTransaction = { navController.navigate(Screen.AddTransaction.createRoute()) },
                    onNavigateToSummary = { navController.navigate(Screen.MonthlySummary.route) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.TransactionList.route) {
                val vm: TransactionListViewModel = viewModel(
                    factory = TransactionListViewModel.Factory(app.transactionRepository, app.categoryRepository)
                )
                TransactionListScreen(
                    viewModel = vm,
                    onAddTransaction = { navController.navigate(Screen.AddTransaction.createRoute()) },
                    onEditTransaction = { id -> navController.navigate(Screen.AddTransaction.createRoute(id)) }
                )
            }

            composable(
                route = Screen.AddTransaction.route,
                arguments = listOf(navArgument("transactionId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStackEntry ->
                val transactionId = backStackEntry.arguments?.getLong("transactionId") ?: -1L
                val vm: AddTransactionViewModel = viewModel(
                    factory = AddTransactionViewModel.Factory(app.transactionRepository, app.categoryRepository, transactionId)
                )
                AddTransactionScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CategoryList.route) {
                val vm: CategoryViewModel = viewModel(
                    factory = CategoryViewModel.Factory(app.categoryRepository, app.transactionRepository)
                )
                CategoryListScreen(
                    viewModel = vm,
                    onAddCategory = { navController.navigate(Screen.AddCategory.createRoute()) },
                    onEditCategory = { id -> navController.navigate(Screen.AddCategory.createRoute(id)) }
                )
            }

            composable(
                route = Screen.AddCategory.route,
                arguments = listOf(navArgument("categoryId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getLong("categoryId") ?: -1L
                val vm: CategoryViewModel = viewModel(
                    factory = CategoryViewModel.Factory(app.categoryRepository, app.transactionRepository)
                )
                AddCategoryScreen(
                    viewModel = vm,
                    categoryId = categoryId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Export.route) {
                val vm: ExportViewModel = viewModel(
                    factory = ExportViewModel.Factory(app.transactionRepository, app.categoryRepository, app.csvExporter)
                )
                ExportScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MonthlySummary.route) {
                val dashEntry = navController.getBackStackEntry(Screen.Dashboard.route)
                val vm: DashboardViewModel = viewModel(
                    viewModelStoreOwner = dashEntry,
                    factory = DashboardViewModel.Factory(app.transactionRepository, app.categoryRepository)
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val monthNames = listOf("Январь","Февраль","Март","Апрель","Май","Июнь","Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь")
                MonthlySummaryScreen(
                    uiState = uiState,
                    monthLabel = "${monthNames[uiState.selectedMonth]} ${uiState.selectedYear}",
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}



