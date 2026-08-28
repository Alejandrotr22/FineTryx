package es.ullr.finetryx.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import es.ullr.finetryx.ui.core.AppLayout
import org.koin.androidx.compose.koinViewModel

@Composable
fun SheetScreen() {

    val viewModel = koinViewModel<SheetViewModel>()
    val state = viewModel.state.collectAsState()

    AppLayout(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {

                },
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Añadir transacción",
                )
            }
        }
    ){
        Column() {
            state.value.sections.forEach { section ->
                Column(
                    Modifier.fillMaxWidth().padding(10.dp, 5.dp)
                        .background(color = section.color.toComposeColor())
                ) {
                    Text(section.name)
                    state.value.transactions.filter { it.sectionId == section.id }.forEach { t ->
                        Text("${t.name} ${t.amount}")
                    }
                }
            }

        }

    }

}

fun String.toComposeColor(): Color {
    val hex = removePrefix("#")

    return when (hex.length) {
        6 -> Color(("FF$hex").toLong(16))
        8 -> Color(hex.toLong(16))
        else -> error("Invalid color: $this")
    }
}