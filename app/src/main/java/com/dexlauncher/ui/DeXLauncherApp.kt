package com.dexlauncher.ui

import android.app.WallpaperManager
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.dexlauncher.data.AppInfo
import com.dexlauncher.data.AppRepository
import com.dexlauncher.data.LauncherPrefs
import com.dexlauncher.ui.components.AppDrawer
import com.dexlauncher.ui.components.AppIcon
import com.dexlauncher.ui.components.ClockWidget
import com.dexlauncher.ui.components.StartMenu
import com.dexlauncher.ui.components.Taskbar
import com.dexlauncher.ui.theme.DesktopBg
import com.dexlauncher.ui.theme.DesktopBgEnd
import com.dexlauncher.window.FreeformHelper
import kotlinx.coroutines.launch

@Composable
fun DeXLauncherApp() {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val prefs = remember { LauncherPrefs(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var showStartMenu by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }
    var pinned by remember { mutableStateOf(prefs.pinnedApps()) }
    var recent by remember { mutableStateOf(prefs.recentApps()) }
    var windowedLaunch by remember { mutableStateOf(prefs.windowedLaunch()) }
    var contextApp by remember { mutableStateOf<AppInfo?>(null) }

    val freeformSupported = remember { FreeformHelper.isFreeformSupported(context) }

    LaunchedEffect(Unit) {
        apps = repository.loadApps()
    }

    fun launch(app: AppInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = app.componentName
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        prefs.addRecent(app.packageName)
        recent = prefs.recentApps()
        FreeformHelper.launch(context, intent, windowedLaunch && freeformSupported)
        showStartMenu = false
        showDrawer = false
    }

    fun toggleWindowed() {
        windowedLaunch = !windowedLaunch
        prefs.setWindowedLaunch(windowedLaunch)
        scope.launch {
            snackbarHostState.showSnackbar(
                when {
                    !windowedLaunch -> "窗口模式已关闭"
                    freeformSupported -> "窗口模式已开启，将尝试以自由窗口启动应用"
                    else -> "当前系统未开启 freeform，仍将全屏启动（可用 ADB/Shizuku 开启）"
                },
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
        DesktopBackground()

        DesktopIcons(
            apps = apps.filter { it.packageName in pinned },
            onLaunch = { launch(it) },
            onLongPress = { contextApp = it },
        )

        ClockWidget(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp),
        )

        AnimatedVisibility(
            visible = showStartMenu,
            enter = fadeIn() + slideInVertically { it / 2 } + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 70.dp),
        ) {
            StartMenu(
                apps = apps,
                onLaunch = { launch(it) },
                onLongPress = { contextApp = it },
            )
        }

        AnimatedVisibility(
            visible = showDrawer,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
        ) {
            AppDrawer(
                apps = apps,
                onLaunch = { launch(it) },
                onLongPress = { contextApp = it },
                onDismiss = { showDrawer = false },
            )
        }

        Taskbar(
            apps = apps,
            pinned = pinned,
            recent = recent,
            windowedLaunch = windowedLaunch,
            onStartClick = { showStartMenu = !showStartMenu },
            onLaunch = { launch(it) },
            onToggleDrawer = { showDrawer = !showDrawer },
            onToggleWindowed = { toggleWindowed() },
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 70.dp),
        )
    }

    contextApp?.let { app ->
        val isPinned = app.packageName in pinned
        AlertDialog(
            onDismissRequest = { contextApp = null },
            title = { Text(app.label) },
            text = {
                Text(
                    if (isPinned) "已固定在桌面和任务栏" else "固定后，图标会出现在桌面和底部任务栏",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isPinned) {
                            prefs.removePinned(app.packageName)
                        } else {
                            prefs.addPinned(app.packageName)
                        }
                        pinned = prefs.pinnedApps()
                        contextApp = null
                    },
                ) {
                    Text(if (isPinned) "取消固定" else "固定到桌面")
                }
            },
            dismissButton = {
                TextButton(onClick = { contextApp = null }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun DesktopBackground() {
    val context = LocalContext.current
    val wallpaper = remember {
        try {
            WallpaperManager.getInstance(context).drawable?.toBitmap()?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DesktopBg, DesktopBgEnd))),
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
        }
    }
}

@Composable
private fun DesktopIcons(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onLongPress: (AppInfo) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(86.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 168.dp, bottom = 84.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(apps, key = { it.componentName.flattenToString() }) { app ->
            AppIcon(
                app = app,
                onLaunch = { onLaunch(app) },
                onLongPress = { onLongPress(app) },
            )
        }
    }
}
