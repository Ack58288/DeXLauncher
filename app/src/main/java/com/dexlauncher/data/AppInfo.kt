package com.dexlauncher.data

import android.content.ComponentName
import android.graphics.Bitmap

/**
 * 一个可启动应用的最小信息。
 */
data class AppInfo(
    val label: String,
    val packageName: String,
    val componentName: ComponentName,
    val icon: Bitmap,
)
