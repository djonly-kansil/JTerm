package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DroidShellScreen
import com.example.ui.TerminalViewModel
import com.example.ui.theme.DroidShellTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DroidShellTheme {
                val terminalViewModel: TerminalViewModel = viewModel(
                    factory = TerminalViewModel.Factory(applicationContext)
                )
                DroidShellScreen(viewModel = terminalViewModel)
            }
        }
    }
}
