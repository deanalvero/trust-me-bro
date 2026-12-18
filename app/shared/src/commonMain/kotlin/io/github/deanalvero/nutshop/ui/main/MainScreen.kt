package io.github.deanalvero.nutshop.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.deanalvero.nutshop.ui.favorites.FavoritesScreen
import io.github.deanalvero.nutshop.ui.more.MoreScreen
import io.github.deanalvero.nutshop.ui.nuts.NutsScreen
import nutshop.app.shared.generated.resources.Res
import nutshop.app.shared.generated.resources.ic_tab_favorites
import nutshop.app.shared.generated.resources.ic_tab_more
import nutshop.app.shared.generated.resources.ic_tab_nuts
import nutshop.app.shared.generated.resources.tab_favorites
import nutshop.app.shared.generated.resources.tab_more
import nutshop.app.shared.generated.resources.tab_nuts
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class MainTab(
    val label: StringResource,
    val icon: DrawableResource
) {
    NUTS(Res.string.tab_nuts, Res.drawable.ic_tab_nuts),
    FAVORITES(Res.string.tab_favorites, Res.drawable.ic_tab_favorites),
    MORE(Res.string.tab_more, Res.drawable.ic_tab_more)
}

@Composable
fun MainScreen() {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.NUTS) }
    val tabStateHolder = rememberSaveableStateHolder()
    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            tabStateHolder.SaveableStateProvider(selectedTab.name) {
                when (selectedTab) {
                    MainTab.NUTS -> NutsScreen()
                    MainTab.FAVORITES -> FavoritesScreen()
                    MainTab.MORE -> MoreScreen()
                }
            }
        }
    }
}
