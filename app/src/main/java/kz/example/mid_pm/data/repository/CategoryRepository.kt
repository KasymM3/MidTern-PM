package kz.example.mid_pm.data.repository

import kotlinx.coroutines.flow.Flow
import kz.example.mid_pm.data.db.CategoryDao
import kz.example.mid_pm.data.model.CategoryEntity

interface CategoryRepository {
    fun getAllCategories(): Flow<List<CategoryEntity>>
    suspend fun getCategoryById(id: Long): CategoryEntity?
    suspend fun insertCategory(category: CategoryEntity): Long
    suspend fun updateCategory(category: CategoryEntity)
    suspend fun deleteCategory(category: CategoryEntity)
}

class CategoryRepositoryImpl(private val dao: CategoryDao) : CategoryRepository {
    override fun getAllCategories() = dao.getAllCategories()
    override suspend fun getCategoryById(id: Long) = dao.getCategoryById(id)
    override suspend fun insertCategory(category: CategoryEntity) = dao.insertCategory(category)
    override suspend fun updateCategory(category: CategoryEntity) = dao.updateCategory(category)
    override suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)
}

