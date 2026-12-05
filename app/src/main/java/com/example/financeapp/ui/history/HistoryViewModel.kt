package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

internal sealed interface HistoryState {
    data object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction> = emptyList(),
        val balance: Long = 0L
    ) : HistoryState

    data class LoadFailed(
        val message: String
    ) : HistoryState
}

internal sealed interface HistoryIntent {
    data object Retry : HistoryIntent
}

internal class HistoryViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    private var observeJob: Job? = null

    init {
        observeTransactions()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observeTransactions()
        }
    }

    private fun observeTransactions() {
        observeJob?.cancel()
        _state.value = HistoryState.Loading
        observeJob = viewModelScope.launch {
            repository.observeTransactions()
                .catch { error ->
                    _state.value = HistoryState.LoadFailed(
                        message = error.message ?: "Не удалось загрузить операции"
                    )
                }
                .collect { transactions ->
                    val balance = transactions.sumOf { it.signedAmount }
                    _state.value = HistoryState.Ready(
                        transactions = transactions,
                        balance = balance
                    )
                }
        }
    }
}
