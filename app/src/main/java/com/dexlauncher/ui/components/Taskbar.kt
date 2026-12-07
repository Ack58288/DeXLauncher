package com.dexlauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dexlauncher.data.AppInfo
import com.dexlauncher.ui.theme.Accent
import com.dexlauncher.ui.theme.TaskbarBg
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 底部任务栏：开始按钮 + 固定应用 + 最近应用 + 窗口化开关 + 应用抽屉 + 时钟。
 */
@Composable
fun Taskbar(
    apps: List<AppInfo>,
    pinned: Set<String>,
    recent: List<String>,
    windowedLaunch: Boolean,
    onStartClick: () -> Unit,
    onLaunch: (AppInfo) -> Unit,
    onToggleDrawer: () -> Unit,
    onToggleWindowed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinnedApps = apps.filter { it.packageName in pinned }
    val recentApps = recent.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }

    Surface(
        color = TaskbarBg,
        modifier = modifier.fillMaxWidth().height(62.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskbarIconButton(Icons.Rounded.Apps, "开始", onStartClick)
            Spacer(Modifier.width(8.dp))
            pinnedApps.forEach { app -> TaskbarAppIcon(app, onLaunch) }
            Spacer(Modifier.weight(1f))
            recentApps.forEach { app -> TaskbarAppIcon(app, onLaunch) }
            Spacer(Modifier.weight(1f))
            TaskbarIconButton(
                imageVector = if (windowedLaunch) Icons.Rounded.CropSquare else Icons.Rounded.CropFree,
                contentDescription = "窗口模式",
                onClick = onToggleWindowed,
                tint = if (windowedLaunch) Accent else Color.White,
            )
            TaskbarIconButton(Icons.Rounded.GridView, "所有应用", onToggleDrawer)
            Spacer(Modifier.width(10.dp))
            TaskbarClock()
        }
    }
}

@Composable
private fun TaskbarIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Color.White,
) {
    IconButton(onClick = onClick) {
        Icon(imageVector, contentDescription, tint = tint)
    }
}

@Composable
private fun TaskbarAppIcon(app: AppInfo, onLaunch: (AppInfo) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.84f else 1f, label = "tbAppScale")
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(interactionSource = interactionSource, indication = null) { onLaunch(app) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = app.icon.asImageBitmap(),
            contentDescription = app.label,
            modifier = Modifier.fillMaxSize().padding(3.dp),
        )
    }
}

@Composable
private fun TaskbarClock() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(30_000)
        }
    }
    Column(horizontalAlignment = Alignment.End) {
        Text(now.format(DateTimeFormatter.ofPattern("HH:mm")), color = Color.White, fontSize = 13.sp)
        Text(
            now.format(DateTimeFormatter.ofPattern("M/d E")),
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 10.sp,
        )
    }
}
