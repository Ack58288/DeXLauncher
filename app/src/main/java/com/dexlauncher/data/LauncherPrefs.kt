package com.dexlauncher.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 简单持久化：任务栏固定应用、最近启动应用、窗口化开关。
 */
class LauncherPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)

    fun pinnedApps(): Set<String> =
        prefs.getStringSet(KEY_PINNED, emptySet())?.toSet() ?: emptySet()

    fun addPinned(packageName: String) {
        val set = pinnedApps().toMutableSet().apply { add(packageName) }
        prefs.edit().putStringSet(KEY_PINNED, set).apply()
    }

    fun removePinned(packageName: String) {
        val set = pinnedApps().toMutableSet().apply { remove(packageName) }
        prefs.edit().putStringSet(KEY_PINNED, set).apply()
    }

    fun recentApps(): List<String> =
        prefs.getString(KEY_RECENT, "")!!
            .split(',')
            .filter { it.isNotBlank() }

    fun addRecent(packageName: String) {
        val list = (recentApps().filter { it != packageName } + packageName).takeLast(MAX_RECENT)
        prefs.edit().putString(KEY_RECENT, list.joinToString(",")).apply()
    }

    fun windowedLaunch(): Boolean = prefs.getBoolean(KEY_WINDOWED, false)

    fun setWindowedLaunch(value: Boolean) {
        prefs.edit().putBoolean(KEY_WINDOWED, value).apply()
    }

    private companion object {
        const val KEY_PINNED = "pinned_apps"
        const val KEY_RECENT = "recent_apps"
        const val KEY_WINDOWED = "windowed_launch"
        const val MAX_RECENT = 6
    }
}
