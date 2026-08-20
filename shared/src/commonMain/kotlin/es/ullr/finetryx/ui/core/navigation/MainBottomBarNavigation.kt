package es.ullr.finetryx.ui.core.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import es.ullr.finetryx.ui.home.HomeState


@Composable
fun MainButtonNavigationBar(
    topLevelRoutes: List<TopLevelRoute>,
    backStack: MutableList<TopLevelRoute>
) {
    var selectedType by remember { mutableStateOf<TopLevelRoute>(Home) }
    NavigationBar {
        topLevelRoutes.forEach { topLevelRoute ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = topLevelRoute.icon,
                        contentDescription = topLevelRoute.contentDescription
                    )
                },
                selected = topLevelRoute == selectedType,
                onClick = {
                    selectedType = topLevelRoute
                    backStack.add(topLevelRoute)
                },

            )
        }
    }
}