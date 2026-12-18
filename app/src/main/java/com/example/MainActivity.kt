package com.example

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.TemperatureDisplayScreen
import com.example.ui.TemperatureViewModel
import com.example.ui.theme.ThermoSpotTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TemperatureViewModel by viewModels {
        TemperatureViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ThermoSpotTheme {
                TemperatureDisplayScreen(viewModel = viewModel)
            }
        }
    }
}
