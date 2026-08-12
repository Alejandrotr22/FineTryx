package es.ullr.finetryx.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import es.ullr.finetryx.ui.core.AppLayout
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onAddTransaction: () -> Unit = {},
) {
    val viewModel = koinViewModel<HomeViewModel>()
    val state = viewModel.state.collectAsState()

    AppLayout(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Añadir transacción",
                )
            }
        }
    ) {
        Column {
            state.value.transactions.forEach { t ->
                Text("${t.name} ${t.amount}€")
            }
        }
    }
}
