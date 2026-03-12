package kz.example.mid_pm.data.repository

import kotlinx.coroutines.flow.Flow
import kz.example.mid_pm.data.db.TransactionDao
import kz.example.mid_pm.data.model.TransactionEntity
import kz.example.mid_pm.data.model.TransactionType

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>
    suspend fun getSumByTypeAndPeriod(type: TransactionType, startDate: Long, endDate: Long): Double
    suspend fun getAllTransactionsSync(): List<TransactionEntity>
    suspend fun insertTransaction(transaction: TransactionEntity): Long
    suspend fun updateTransaction(transaction: TransactionEntity)
    suspend fun deleteTransaction(transaction: TransactionEntity)
    suspend fun deleteTransactionById(id: Long)
}

class TransactionRepositoryImpl(private val dao: TransactionDao) : TransactionRepository {
    override fun getAllTransactions() = dao.getAllTransactions()
    override fun getTransactionsByDateRange(startDate: Long, endDate: Long) =
        dao.getTransactionsByDateRange(startDate, endDate)
    override suspend fun getSumByTypeAndPeriod(type: TransactionType, startDate: Long, endDate: Long) =
        dao.getSumByTypeAndPeriod(type, startDate, endDate) ?: 0.0
    override suspend fun getAllTransactionsSync() = dao.getAllTransactionsSync()
    override suspend fun insertTransaction(transaction: TransactionEntity) = dao.insertTransaction(transaction)
    override suspend fun updateTransaction(transaction: TransactionEntity) = dao.updateTransaction(transaction)
    override suspend fun deleteTransaction(transaction: TransactionEntity) = dao.deleteTransaction(transaction)
    override suspend fun deleteTransactionById(id: Long) = dao.deleteTransactionById(id)
}

