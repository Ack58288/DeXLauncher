package com.dexlauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 查询设备上所有带 LAUNCHER 入口的应用。
 */
class AppRepository(private val context: Context) {

    suspend fun loadApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        // 按屏幕密度计算图标尺寸，保证清晰且避免自适应图标被裁空
        val iconSize = (56 * context.resources.displayMetrics.density).toInt().coerceAtLeast(96)
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = context.packageManager
        val resolved = pm.queryIntentActivities(intent, 0)
        resolved
            .mapNotNull { info ->
                try {
                    AppInfo(
                        label = info.loadLabel(pm).toString(),
                        packageName = info.activityInfo.packageName,
                        componentName = ComponentName(
                            info.activityInfo.packageName,
                            info.activityInfo.name,
                        ),
                        icon = info.loadIcon(pm).toBitmap(iconSize, iconSize),
                    )
                } catch (_: Exception) {
                    null
                }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}
