package com.example.financeapp

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryIntent
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceNavigation(
    repository: TransactionRepository? = null
) {
    val context = LocalContext.current.applicationContext
    val appRepository = repository ?: remember(context) {
        val db = TransactionDatabase.open(context)
        RoomTransactionRepository(db.transactionDao())
    }

    val navController = rememberNavController()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startDestination = HISTORY_ROUTE,
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            composable(HISTORY_ROUTE) {
                val historyViewModel: HistoryViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return HistoryViewModel(appRepository) as T
                        }
                    }
                )
                val state by historyViewModel.state.collectAsStateWithLifecycle()

                HistoryScreen(
                    state = state,
                    onRetry = { historyViewModel.onIntent(HistoryIntent.Retry) },
                    onAddClick = {
                        navController.navigate(EDITOR_ROUTE) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(EDITOR_ROUTE) {
                val editorViewModel: EditorViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return EditorViewModel(appRepository) as T
                        }
                    }
                )
                val state by editorViewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(state.status) {
                    if (state.status == EditorStatus.SAVED) {
                        navController.popBackStack()
                    }
                }

                EditorScreen(
                    state = state,
                    onIntent = editorViewModel::onIntent
                )
            }
        }
    }
}
