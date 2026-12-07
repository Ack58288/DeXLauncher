package com.dexlauncher.window

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.provider.Settings

/**
 * 自由窗口能力。
 *
 * 华为/荣耀把标准 freeform（windowingMode=2）降级成了画中画，真正的窗口模式是
 * 私有数值：102 = hwMultiwindow-freeform（悬浮窗），105 = hwPCMultiwindow-freeform（PC 窗口）。
 * 这里通过反射调用 ActivityOptions.setLaunchWindowingMode 覆盖成华为私有模式，
 * 配合 setLaunchBounds 控制窗口位置与大小。
 */
object FreeformHelper {

    private const val WINDOWING_MODE_HW_FREEFORM = 102      // 华为悬浮窗，可缩放
    private const val WINDOWING_MODE_HW_PC_FREEFORM = 105   // 华为 PC 窗口，带标题栏

    private fun isHonorDevice(): Boolean {
        val m = Build.MANUFACTURER ?: ""
        val b = Build.BRAND ?: ""
        return m.contains("honor", true) || m.contains("hihonor", true) ||
                b.contains("honor", true)
    }

    /** 检测是否支持自由窗口（荣耀设备始终尝试华为私有模式）。 */
    fun isFreeformSupported(context: Context): Boolean {
        if (isHonorDevice()) return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
        } else {
            Settings.Global.getInt(context.contentResolver, "enable_freeform_support", 0) == 1
        }
    }

    /**
     * 启动应用。windowed=true 时尝试以华为自由窗口启动。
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
        val top = (dm.heightPixels - height) / 3
        val bounds = Rect(left, top, left + width, top + height)

        val options = ActivityOptions.makeBasic()
        options.setLaunchBounds(bounds)
        // 先试 PC 窗口（105），失败回退悬浮窗（102）
        if (!setWindowingMode(options, WINDOWING_MODE_HW_PC_FREEFORM)) {
            setWindowingMode(options, WINDOWING_MODE_HW_FREEFORM)
        }

        try {
            context.startActivity(intent, options.toBundle())
        } catch (_: Exception) {
            context.startActivity(intent)
        }
    }

    @SuppressLint("BlockedPrivateApi")
    private fun setWindowingMode(options: ActivityOptions, mode: Int): Boolean {
        return try {
            val method = ActivityOptions::class.java.getDeclaredMethod(
                "setLaunchWindowingMode",
                Int::class.javaPrimitiveType,
            )
            method.isAccessible = true
            method.invoke(options, mode)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
