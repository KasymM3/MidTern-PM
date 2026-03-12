package kz.example.mid_pm

import android.app.Application
import kz.example.mid_pm.data.csv.CsvExporter
import kz.example.mid_pm.data.db.AppDatabase
import kz.example.mid_pm.data.repository.CategoryRepositoryImpl
import kz.example.mid_pm.data.repository.TransactionRepositoryImpl

class BudgetTrackerApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val transactionRepository by lazy { TransactionRepositoryImpl(database.transactionDao()) }
    val categoryRepository by lazy { CategoryRepositoryImpl(database.categoryDao()) }
    val csvExporter by lazy { CsvExporter(this) }
}

