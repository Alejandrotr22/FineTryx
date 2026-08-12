package es.ullr.finetryx.ui.transaction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TransactionScreen(
    onBack: () -> Unit,
    viewModel: TransactionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()


    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }
        TransactionForm(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            onSubmit = {
                viewModel.saveTransaction(it)
                onBack()
            }
        )
        state.error?.let { error ->
            Text(error)
        }
    }
}
