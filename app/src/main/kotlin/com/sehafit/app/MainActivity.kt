package com.sehafit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sehafit.app.ui.SehaFitApp
import com.sehafit.app.ui.SehaFitViewModel
import com.sehafit.app.ui.theme.SehaFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SehaFitTheme {
                val vm: SehaFitViewModel = viewModel(factory = SehaFitViewModel.factory(applicationContext))
                SehaFitApp(viewModel = vm)
            }
        }
    }
}
