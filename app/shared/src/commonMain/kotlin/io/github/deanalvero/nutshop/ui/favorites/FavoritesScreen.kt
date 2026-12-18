package io.github.deanalvero.nutshop.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.deanalvero.nutshop.core.catalog.NutCatalog
import io.github.deanalvero.nutshop.core.model.NutId
import io.github.deanalvero.nutshop.ui.components.NutCard
import io.github.deanalvero.nutshop.ui.components.nameRes
import io.github.deanalvero.nutshop.ui.theme.NutshopTheme
import nutshop.app.shared.generated.resources.Res
import nutshop.app.shared.generated.resources.action_remove
import nutshop.app.shared.generated.resources.action_remove_favorite
import nutshop.app.shared.generated.resources.favorites_empty
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FavoritesContent(uiState = uiState, onRemoveClick = viewModel::onRemoveClick)
}

@Composable
fun FavoritesContent(
    uiState: FavoritesUiState,
    onRemoveClick: (NutId) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!uiState.isLoading && uiState.items.isEmpty()) {
        Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(Res.string.favorites_empty), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(uiState.items, key = { it.id.key }) { nut ->
            val removeLabel = stringResource(Res.string.action_remove_favorite, stringResource(nut.id.nameRes))
            NutCard(nut = nut) {
                OutlinedButton(
                    onClick = { onRemoveClick(nut.id) },
                    modifier = Modifier.semantics { contentDescription = removeLabel }
                ) {
                    Text(stringResource(Res.string.action_remove))
                }
            }
        }
    }
}

@Preview
@Composable
private fun FavoritesContentPreview() {
    NutshopTheme {
        Surface {
            FavoritesContent(
                uiState = FavoritesUiState(
                    items = NutCatalog.all.filter { nut -> nut.id == NutId.CASHEW || nut.id == NutId.PECAN },
                    isLoading = false
                ),
                onRemoveClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun FavoritesContentEmptyPreview() {
    NutshopTheme {
        Surface {
            FavoritesContent(uiState = FavoritesUiState(isLoading = false), onRemoveClick = {})
        }
    }
}
