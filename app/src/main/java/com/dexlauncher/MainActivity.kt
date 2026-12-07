package com.dexlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dexlauncher.ui.DeXLauncherApp
import com.dexlauncher.ui.theme.DeXLauncherTheme
import org.lsposed.hiddenapibypass.HiddenApiBypass

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 绕过 hidden API 限制，允许反射调用 ActivityOptions.setLaunchWindowingMode
        try {
            HiddenApiBypass.addHiddenApiExemptions("Landroid/app/ActivityOptions;")
        } catch (_: Throwable) {
        }
        enableEdgeToEdge()
        setContent {
            DeXLauncherTheme {
                DeXLauncherApp()
            }
        }
    }
}
