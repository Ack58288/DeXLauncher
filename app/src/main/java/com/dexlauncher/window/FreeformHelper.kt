package com.dexlauncher.window

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.provider.Settings

/**
 * 自由窗口（freeform）相关能力。
 * 注意：能否真正以窗口启动取决于系统是否开启 freeform（很多 ROM 需要
 * ADB/Shizuku 执行 `settings put global enable_freeform_support 1`）。
 */
object FreeformHelper {

    /** 检测当前设备是否支持自由窗口。 */
    fun isFreeformSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
        } else {
            val v = Settings.Global.getInt(
                context.contentResolver,
                "enable_freeform_support",
                0,
            )
            v == 1
        }
    }

    /**
     * 启动应用。windowed=true 时尝试以自由窗口启动（系统不支持时会退回全屏）。
     */
    fun launch(context: Context, intent: Intent, windowed: Boolean) {
        if (!windowed) {
            context.startActivity(intent)
            return
        }
        val dm = context.resources.displayMetrics
        val width = (dm.widthPixels * 0.62f).toInt()
        val height = (dm.heightPixels * 0.68f).toInt()
        val left = (dm.widthPixels - width) / 2
        val top = (dm.heightPixels - height) / 4
        val bounds = Rect(left, top, left + width, top + height)
        val options = ActivityOptions.makeBasic()
        options.launchBounds = bounds
        try {
            context.startActivity(intent, options.toBundle())
        } catch (_: Exception) {
            context.startActivity(intent)
        }
    }
}
