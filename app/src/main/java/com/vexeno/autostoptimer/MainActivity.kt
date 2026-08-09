package com.vexeno.autostoptimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vexeno.autostoptimer.presentation.AutoStopAppScreen
import com.vexeno.autostoptimer.presentation.MainViewModel
import com.vexeno.autostoptimer.presentation.theme.AutoStopTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: MainViewModel = viewModel()
            AutoStopTimerTheme(preset = viewModel.themeKey) {
                AutoStopAppScreen(viewModel)
            }
        }
    }
}
