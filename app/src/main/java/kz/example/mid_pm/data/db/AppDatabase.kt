package kz.example.mid_pm.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kz.example.mid_pm.data.model.CategoryEntity
import kz.example.mid_pm.data.model.TransactionEntity
import kz.example.mid_pm.data.model.TransactionType

class TransactionTypeConverter {
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(TransactionTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE categories ADD COLUMN monthlyLimit REAL")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "budget_tracker_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.categoryDao()?.let { dao ->
                                    val defaults = listOf(
                                        CategoryEntity(name = "Продукты", iconName = "shopping_cart", colorHex = "#4CAF50"),
                                        CategoryEntity(name = "Транспорт", iconName = "directions_car", colorHex = "#2196F3"),
                                        CategoryEntity(name = "Жильё", iconName = "home", colorHex = "#9C27B0"),
                                        CategoryEntity(name = "Рестораны", iconName = "restaurant", colorHex = "#FF9800"),
                                        CategoryEntity(name = "Здоровье", iconName = "local_hospital", colorHex = "#F44336"),
                                        CategoryEntity(name = "Развлечения", iconName = "movie", colorHex = "#E91E63"),
                                        CategoryEntity(name = "Одежда", iconName = "checkroom", colorHex = "#00BCD4"),
                                        CategoryEntity(name = "Образование", iconName = "school", colorHex = "#3F51B5"),
                                        CategoryEntity(name = "Зарплата", iconName = "payments", colorHex = "#1B8A5A"),
                                        CategoryEntity(name = "Подработка", iconName = "work", colorHex = "#8BC34A"),
                                        CategoryEntity(name = "Прочее", iconName = "category", colorHex = "#607D8B")
                                    )
                                    defaults.forEach { dao.insertCategory(it) }
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

