package es.ullr.finetryx.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import es.ullr.finetryx.ui.core.AppLayout
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen() {
    val viewModel = koinViewModel<HomeViewModel>()
    val state = viewModel.state.collectAsState()

    AppLayout {
        Column {
            Text(state.value.homeText)
            state.value.transactions.forEach { t ->
                Text("${t.name} ${t.amount}")
            }
        }
    }
}
