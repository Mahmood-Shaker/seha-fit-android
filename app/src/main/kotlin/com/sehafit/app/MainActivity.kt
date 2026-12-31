package com.sehafit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sehafit.app.ui.SehaFitApp
import com.sehafit.app.ui.SehaFitViewModel
import com.sehafit.app.ui.theme.SehaFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SehaFitViewModel = viewModel(factory = SehaFitViewModel.factory(applicationContext))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            SehaFitTheme(
                themePreset = uiState.state.themePreset,
                appearanceMode = uiState.state.appearanceMode
            ) {
                SehaFitApp(viewModel = vm)
            }
        }
    }
}
