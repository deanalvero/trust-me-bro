package io.github.deanalvero.nutshop.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isSensitiveData
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.deanalvero.nutshop.core.auth.CredentialPolicy
import io.github.deanalvero.nutshop.ui.theme.NutshopTheme
import nutshop.app.shared.generated.resources.Res
import nutshop.app.shared.generated.resources.app_name
import nutshop.app.shared.generated.resources.login_error_credentials
import nutshop.app.shared.generated.resources.login_error_input
import nutshop.app.shared.generated.resources.login_error_unavailable
import nutshop.app.shared.generated.resources.login_password
import nutshop.app.shared.generated.resources.login_submit
import nutshop.app.shared.generated.resources.login_username
import nutshop.app.shared.generated.resources.nut_hazelnut
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(viewModel: LoginViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val username = rememberTextFieldState()
    val password = remember { TextFieldState() }
    LoginContent(
        uiState = uiState,
        username = username,
        password = password,
        onSubmit = {
            viewModel.onSubmit(username.text.toString(), password.text)
            password.clearText()
        }
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    username: TextFieldState,
    password: TextFieldState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(Res.drawable.nut_hazelnut), contentDescription = null, modifier = Modifier.size(96.dp))
        Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            state = username,
            label = { Text(stringResource(Res.string.login_username)) },
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = InputTransformation.maxLength(CredentialPolicy.MAX_USERNAME_LENGTH),
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth().semantics { isSensitiveData = true }
        )
        OutlinedSecureTextField(
            state = password,
            label = { Text(stringResource(Res.string.login_password)) },
            inputTransformation = InputTransformation.maxLength(CredentialPolicy.MAX_PASSWORD_LENGTH),
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            onKeyboardAction = { onSubmit() },
            modifier = Modifier.fillMaxWidth().semantics { isSensitiveData = true }
        )
        uiState.error?.let { error ->
            Text(stringResource(error.message), color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = onSubmit, enabled = !uiState.isSubmitting, modifier = Modifier.fillMaxWidth()) {
            if (uiState.isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(Res.string.login_submit))
            }
        }
    }
}

private val LoginError.message: StringResource
    get() = when (this) {
        LoginError.INVALID_INPUT -> Res.string.login_error_input
        LoginError.INVALID_CREDENTIALS -> Res.string.login_error_credentials
        LoginError.UNAVAILABLE -> Res.string.login_error_unavailable
    }

@Preview
@Composable
private fun LoginContentPreview() {
    NutshopTheme {
        Surface {
            LoginContent(
                uiState = LoginUiState(error = LoginError.INVALID_INPUT),
                username = rememberTextFieldState("hazel.lover"),
                password = remember { TextFieldState() },
                onSubmit = {}
            )
        }
    }
}
