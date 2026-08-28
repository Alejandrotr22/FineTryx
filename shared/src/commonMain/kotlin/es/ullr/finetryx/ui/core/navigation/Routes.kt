package es.ullr.finetryx.ui.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey

@Serializable
sealed interface TopLevelRoute: Route {
    val icon: ImageVector
    val contentDescription: String
}

@Serializable
data object Home : TopLevelRoute {
    override val icon = Icons.Default.Home
    override val contentDescription = "Home"
}

@Serializable
data object ExpensesSheets : TopLevelRoute {
    override val icon = Icons.Default.List
    override val contentDescription = "Expenses Sheets"
}

@Serializable
data object History : TopLevelRoute {
    override val icon = Icons.Default.Build
    override val contentDescription = "History"
}

@Serializable
data object CurrentMonth : TopLevelRoute {
    override val icon = Icons.Default.AccountBox
    override val contentDescription = "Current Month"
}

@Serializable
data object Charts : TopLevelRoute {
    override val icon = Icons.Default.Search
    override val contentDescription = "Charts"
}

@Serializable
data object AddTransaction : Route

@Serializable
data object Settings : Route

val TopLevelRoutes: List<TopLevelRoute> = listOf(
    Home,
    ExpensesSheets,
    History,
    CurrentMonth,
    Charts
)

