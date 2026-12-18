package io.github.deanalvero.nutshop.ui.nuts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.deanalvero.nutshop.core.catalog.NutCatalog
import io.github.deanalvero.nutshop.core.model.NutId
import io.github.deanalvero.nutshop.ui.components.NutCard
import io.github.deanalvero.nutshop.ui.components.nameRes
import io.github.deanalvero.nutshop.ui.theme.NutshopTheme
import nutshop.app.shared.generated.resources.Res
import nutshop.app.shared.generated.resources.action_add_favorite
import nutshop.app.shared.generated.resources.action_remove_favorite
import nutshop.app.shared.generated.resources.ic_favorite
import nutshop.app.shared.generated.resources.ic_favorite_border
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NutsScreen(viewModel: NutsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    NutsContent(uiState = uiState, onFavoriteClick = viewModel::onFavoriteClick)
}

@Composable
fun NutsContent(
    uiState: NutsUiState,
    onFavoriteClick: (NutItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(uiState.items, key = { it.nut.id.key }) { item ->
            NutCard(nut = item.nut) {
                IconToggleButton(checked = item.isFavorite, onCheckedChange = { onFavoriteClick(item) }) {
                    Icon(
                        painter = painterResource(if (item.isFavorite) Res.drawable.ic_favorite else Res.drawable.ic_favorite_border),
                        contentDescription = stringResource(
                            if (item.isFavorite) Res.string.action_remove_favorite else Res.string.action_add_favorite,
                            stringResource(item.nut.id.nameRes)
                        )
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun NutsContentPreview() {
    NutshopTheme {
        Surface {
            NutsContent(
                uiState = NutsUiState(
                    items = NutCatalog.all.map { nut -> NutItem(nut, isFavorite = nut.id == NutId.PECAN) },
                    isLoading = false
                ),
                onFavoriteClick = {}
            )
        }
    }
}
