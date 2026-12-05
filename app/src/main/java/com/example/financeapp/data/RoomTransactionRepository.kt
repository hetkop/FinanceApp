package com.example.financeapp.data

import com.example.financeapp.TransactionDao
import com.example.financeapp.TransactionEntity
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<Transaction>> {
        return dao.observeAll().map { entities ->
            entities.map { entity ->
                Transaction(
                    id = entity.id,
                    amount = entity.amount.toLong(),
                    type = entity.type,
                    description = entity.description
                )
            }
        }
    }

    override suspend fun add(transaction: Transaction) {
        val entity = TransactionEntity(
            id = transaction.id,
            amount = transaction.amount.toInt(),
            type = transaction.type,
            description = transaction.description
        )
        dao.insert(entity)
    }
}
