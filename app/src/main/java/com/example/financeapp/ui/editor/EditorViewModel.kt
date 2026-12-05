package com.example.financeapp.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.TransactionType
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class EditorStatus {
    IDLE,
    SAVING,
    SAVED,
    INVALID_INPUT,
    SAVE_FAILED
}

internal data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.IDLE,
    val isAmountError: Boolean = false,
    val isDescriptionError: Boolean = false
)

internal sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeSelected(val type: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

internal class EditorViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        if (_state.value.status == EditorStatus.SAVING) return

        when (intent) {
            is EditorIntent.AmountChanged -> {
                _state.update {
                    it.copy(
                        amount = intent.value,
                        status = EditorStatus.IDLE,
                        isAmountError = false
                    )
                }
            }

            is EditorIntent.DescriptionChanged -> {
                _state.update {
                    it.copy(
                        description = intent.value,
                        status = EditorStatus.IDLE,
                        isDescriptionError = false
                    )
                }
            }

            is EditorIntent.TypeSelected -> {
                _state.update {
                    it.copy(type = intent.type, status = EditorStatus.IDLE)
                }
            }

            EditorIntent.Save -> save()
        }
    }

    private fun save() {
        val current = _state.value
        val parsedAmount = current.amount.trim().toIntOrNull()
        val trimmedDescription = current.description.trim()

        val amountInvalid = parsedAmount == null || parsedAmount <= 0
        val descriptionInvalid = trimmedDescription.isEmpty()

        if (amountInvalid || descriptionInvalid) {
            _state.update {
                it.copy(
                    status = EditorStatus.INVALID_INPUT,
                    isAmountError = amountInvalid,
                    isDescriptionError = descriptionInvalid
                )
            }
            return
        }

        _state.update {
            it.copy(
                status = EditorStatus.SAVING,
                isAmountError = false,
                isDescriptionError = false
            )
        }

        viewModelScope.launch {
            try {
                repository.add(
                    Transaction(
                        amount = parsedAmount!!.toLong(),
                        type = current.type,
                        description = trimmedDescription
                    )
                )
                _state.update { it.copy(status = EditorStatus.SAVED) }
            } catch (_: Exception) {
                _state.update { it.copy(status = EditorStatus.SAVE_FAILED) }
            }
        }
    }
}
