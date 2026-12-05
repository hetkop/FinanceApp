package com.example.financeapp

import com.example.financeapp.domain.Transaction
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {

    @Test
    fun balanceCalculationDoesNotOverflowOnMaxIntValues() {
        val transactions = listOf(
            Transaction(
                amount = Int.MAX_VALUE.toLong(),
                type = TransactionType.INCOME,
                description = "Доход 1"
            ),
            Transaction(
                amount = Int.MAX_VALUE.toLong(),
                type = TransactionType.INCOME,
                description = "Доход 2"
            ),
            Transaction(
                amount = 1L,
                type = TransactionType.EXPENSE,
                description = "Расход"
            )
        )

        val balance = transactions.sumOf { it.signedAmount }

        assertEquals(4_294_967_293L, balance)
    }
}
