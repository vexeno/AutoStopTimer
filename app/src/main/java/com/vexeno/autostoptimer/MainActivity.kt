package com.vexeno.autostoptimer

import android.app.ActivityManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vexeno.autostoptimer.presentation.AutoStopAppScreen
import com.vexeno.autostoptimer.presentation.MainViewModel
import com.vexeno.autostoptimer.presentation.theme.AutoStopTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: MainViewModel = viewModel()
            LaunchedEffect(viewModel.hideFromRecents) {
                setExcludeFromRecents(viewModel.hideFromRecents)
            }
            AutoStopTimerTheme(preset = viewModel.themeKey) {
                AutoStopAppScreen(viewModel)
            }
        }
    }

    private fun setExcludeFromRecents(exclude: Boolean) {
        val activityManager = getSystemService(ActivityManager::class.java)
        activityManager.appTasks.firstOrNull()?.setExcludeFromRecents(exclude)
    }
}
