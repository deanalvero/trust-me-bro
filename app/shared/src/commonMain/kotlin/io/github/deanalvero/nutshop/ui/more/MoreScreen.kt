package io.github.deanalvero.nutshop.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.deanalvero.nutshop.ui.theme.NutshopTheme
import nutshop.app.shared.generated.resources.Res
import nutshop.app.shared.generated.resources.action_cancel
import nutshop.app.shared.generated.resources.delete_data_button
import nutshop.app.shared.generated.resources.delete_data_confirm
import nutshop.app.shared.generated.resources.delete_data_failed
import nutshop.app.shared.generated.resources.delete_data_message
import nutshop.app.shared.generated.resources.delete_data_title
import nutshop.app.shared.generated.resources.more_log_out
import nutshop.app.shared.generated.resources.more_signed_in_as
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MoreScreen(viewModel: MoreViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MoreContent(
        uiState = uiState,
        onLogoutClick = viewModel::onLogoutClick,
        onDeleteDataClick = viewModel::onDeleteDataClick,
        onDeleteDataConfirm = viewModel::onDeleteDataConfirm,
        onDeleteDataDismiss = viewModel::onDeleteDataDismiss
    )
}

@Composable
fun MoreContent(
    uiState: MoreUiState,
    onLogoutClick: () -> Unit,
    onDeleteDataClick: () -> Unit,
    onDeleteDataConfirm: () -> Unit,
    onDeleteDataDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        uiState.username?.let { username ->
            Text(stringResource(Res.string.more_signed_in_as, username), style = MaterialTheme.typography.titleMedium)
        }
        Button(onClick = onLogoutClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.more_log_out))
        }
        OutlinedButton(
            onClick = onDeleteDataClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.delete_data_button))
        }
        if (uiState.deleteDataState == DeleteDataState.FAILED) {
            Text(stringResource(Res.string.delete_data_failed), color = MaterialTheme.colorScheme.error)
        }
    }
    if (uiState.deleteDataState == DeleteDataState.CONFIRMING || uiState.deleteDataState == DeleteDataState.DELETING) {
        val idle = uiState.deleteDataState == DeleteDataState.CONFIRMING
        AlertDialog(
            onDismissRequest = onDeleteDataDismiss,
            title = { Text(stringResource(Res.string.delete_data_title)) },
            text = { Text(stringResource(Res.string.delete_data_message)) },
            confirmButton = {
                TextButton(onClick = onDeleteDataConfirm, enabled = idle) {
                    Text(stringResource(Res.string.delete_data_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDataDismiss, enabled = idle) {
                    Text(stringResource(Res.string.action_cancel))
                }
            }
        )
    }
}

@Preview
@Composable
private fun MoreContentPreview() {
    NutshopTheme {
        Surface {
            MoreContent(
                uiState = MoreUiState(username = "hazel.lover"),
                onLogoutClick = {},
                onDeleteDataClick = {},
                onDeleteDataConfirm = {},
                onDeleteDataDismiss = {}
            )
        }
    }
}

@Preview
@Composable
private fun MoreContentDeleteDialogPreview() {
    NutshopTheme {
        Surface {
            MoreContent(
                uiState = MoreUiState(username = "hazel.lover", deleteDataState = DeleteDataState.CONFIRMING),
                onLogoutClick = {},
                onDeleteDataClick = {},
                onDeleteDataConfirm = {},
                onDeleteDataDismiss = {}
            )
        }
    }
}
