package es.ullr.finetryx.ui.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import es.ullr.finetryx.ui.home.HomeScreen
import es.ullr.finetryx.ui.sheet.SheetScreen
import es.ullr.finetryx.ui.sheetsList.SheetListScreen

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
                SheetListScreen()
            }
            entry<History> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("History")
                }
            }
            entry<CurrentMonth> {
                SheetScreen()
            }
            entry<Charts> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("Charts")
                }
            }

        }
    )
}
