package es.ullr.finetryx.ui.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import es.ullr.finetryx.ui.home.HomeScreen
import es.ullr.finetryx.ui.transaction.TransactionScreen

@Composable
fun MainNavigationWrapper(
    backStack: MutableList<TopLevelRoute>
) {

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen()
            }
            entry<ExpensesSheets> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("ExpensesSheets")
                }
            }
            entry<History> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("History")
                }
            }
            entry<CurrentMonth> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("CurrentMonth")
                }
            }
            entry<Charts> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("Charts")
                }
            }
        }
    )
}
