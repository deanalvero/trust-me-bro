package io.github.deanalvero.nutshop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.github.deanalvero.nutshop.ui.login.LoginScreen
import io.github.deanalvero.nutshop.ui.main.MainScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object LoginRoute : NavKey

@Serializable
data object MainRoute : NavKey

private val navConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(LoginRoute::class)
            subclass(MainRoute::class)
        }
    }
}

@Composable
fun NutshopNavDisplay(signedIn: Boolean) {
    val target: NavKey = if (signedIn) MainRoute else LoginRoute
    val backStack = rememberNavBackStack(navConfiguration, target)
    LaunchedEffect(target) {
        if (backStack.lastOrNull() != target) {
            backStack.add(target)
            backStack.removeAll { it != target }
        }
    }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<LoginRoute> { LoginScreen() }
            entry<MainRoute> { MainScreen() }
        }
    )
}
