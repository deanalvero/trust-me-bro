package io.github.deanalvero.nutshop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.deanalvero.nutshop.model.SessionState
import io.github.deanalvero.nutshop.ui.navigation.NutshopNavDisplay
import io.github.deanalvero.nutshop.ui.theme.NutshopTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NutshopApp(viewModel: AppViewModel = koinViewModel()) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    NutshopTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (val state = sessionState) {
                SessionState.Unknown -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                else -> NutshopNavDisplay(signedIn = state is SessionState.SignedIn)
            }
        }
    }
}
