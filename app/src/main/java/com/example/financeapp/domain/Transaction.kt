package com.example.financeapp.domain

import com.example.financeapp.TransactionType

internal data class Transaction(
    val id: Long = 0L,
    val amount: Long,
    val type: TransactionType,
    val description: String
) {
    val signedAmount: Long
        get() = when (type) {
            TransactionType.INCOME -> amount
            TransactionType.EXPENSE -> -amount
        }
}
