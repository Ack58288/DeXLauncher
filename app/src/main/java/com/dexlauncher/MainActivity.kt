package com.dexlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dexlauncher.ui.DeXLauncherApp
import com.dexlauncher.ui.theme.DeXLauncherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeXLauncherTheme {
                DeXLauncherApp()
            }
        }
    }
}
