package es.ullr.finetryx.ui.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Routes : NavKey {

    @Serializable
    data object Home : Routes

    @Serializable
    data object CreateTransaction : Routes

}
