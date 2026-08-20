package es.ullr.finetryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import es.ullr.finetryx.ui.core.navigation.Home
import es.ullr.finetryx.ui.core.navigation.MainButtonNavigationBar
import es.ullr.finetryx.ui.core.navigation.MainNavigationWrapper
import es.ullr.finetryx.ui.core.navigation.Route
import es.ullr.finetryx.ui.core.navigation.TopLevelRoute
import es.ullr.finetryx.ui.core.navigation.TopLevelRoutes

@Composable
@Preview
fun App() {
    MaterialTheme {

        val backStack: MutableList<TopLevelRoute> =
            rememberSerializable(serializer = SnapshotStateListSerializer()) {
                mutableStateListOf(Home)
            }

        Scaffold(
            bottomBar = { MainButtonNavigationBar(TopLevelRoutes, backStack) }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)){
                MainNavigationWrapper(backStack)
            }

        }
    }
}
