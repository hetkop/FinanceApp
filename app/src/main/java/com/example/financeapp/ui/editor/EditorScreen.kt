package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.TransactionType

@Composable
@Suppress("FunctionNaming")
internal fun EditorScreen(
    state: EditorState,
    onIntent: (EditorIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSaving = state.status == EditorStatus.SAVING

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TypeSelectorRow(
            selectedType = state.type,
            enabled = !isSaving,
            onTypeSelected = { onIntent(EditorIntent.TypeSelected(it)) }
        )

        OutlinedTextField(
            value = state.amount,
            onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
            enabled = !isSaving,
            isError = state.isAmountError,
            label = { Text(stringResource(R.string.transaction_amount)) },
            supportingText = if (state.isAmountError) {
                { Text(stringResource(R.string.error_invalid_amount)) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.description,
            onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
            enabled = !isSaving,
            isError = state.isDescriptionError,
            label = { Text(stringResource(R.string.transaction_description)) },
            supportingText = if (state.isDescriptionError) {
                { Text(stringResource(R.string.error_empty_description)) }
            } else {
                null
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.status == EditorStatus.SAVE_FAILED) {
            Text(
                text = stringResource(R.string.transaction_database_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = { onIntent(EditorIntent.Save) },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.action_save))
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TypeSelectorRow(
    selectedType: TransactionType,
    enabled: Boolean,
    onTypeSelected: (TransactionType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedType == TransactionType.EXPENSE,
            onClick = { onTypeSelected(TransactionType.EXPENSE) },
            enabled = enabled,
            label = { Text(stringResource(R.string.transaction_expense)) }
        )
        FilterChip(
            selected = selectedType == TransactionType.INCOME,
            onClick = { onTypeSelected(TransactionType.INCOME) },
            enabled = enabled,
            label = { Text(stringResource(R.string.transaction_income)) }
        )
    }
}
