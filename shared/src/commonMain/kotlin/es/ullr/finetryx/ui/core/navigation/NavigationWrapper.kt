package es.ullr.finetryx.ui.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import es.ullr.finetryx.ui.core.navigation.Routes.Home
import es.ullr.finetryx.ui.home.HomeScreen

@Composable
fun NavigationWrapper() {
    val backStack = rememberNavBackStack(Home)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen()
            }
        }
    )
}
