# DeX Launcher

一个类三星 DeX 的原生 Android 桌面启动器（Launcher）：在手机内屏直接呈现桌面模式，
带壁纸、应用图标、应用抽屉、底部任务栏、开始菜单、时钟和动画，追求流畅与美观。

## 功能

- **桌面**：使用系统壁纸（叠加深色遮罩保证图标可读）+ 居中时钟 + 应用图标网格
- **应用抽屉**：全屏列出所有已安装应用，支持搜索
- **开始菜单**：从任务栏左侧弹出，搜索 + 应用网格
- **底部任务栏**：开始按钮、固定应用、最近启动应用、窗口化开关、应用抽屉入口、时钟
- **长按图标**：固定到桌面/任务栏 或 取消固定
- **窗口化**：开启后尝试以自由窗口（freeform）启动应用，受系统支持度限制
- **动画**：图标按压缩放、菜单/抽屉滑入滑出、网格逐项渐入

## 技术栈

- Kotlin + Jetpack Compose (Material 3)
- minSdk 26 (Android 8.0) / targetSdk 34
- AGP 8.4.2 / Gradle 8.6 / Kotlin 2.0.0

## 云端编译（GitHub Actions）

1. 在 GitHub 新建一个仓库（例如 `DeXLauncher`），**不要**勾选自动生成 README/.gitignore。
2. 把本项目所有文件推送到该仓库（见下方命令）。
3. 推送后到仓库的 **Actions** 页签，点 **Build APK** → **Run workflow**（手动触发），
   或给仓库打个 `v*` 标签（如 `v1.0`）自动触发。
4. 构建完成后，在该次运行的 **Artifacts** 里下载 `DeXLauncher-APK`，解压得到 APK。

### 推送命令（在本机或电脑执行）

```bash
cd DeXLauncher
git init
git add .
git commit -m "DeX Launcher 初版"
git branch -M main
git remote add origin https://github.com/<你的用户名>/DeXLauncher.git
git push -u origin main
```

## 安装

1. 把下载的 APK 传到手机并安装（允许「未知来源」）。
2. 按 Home 键，系统会询问默认桌面，选择 **DeX Launcher** → 设为始终。
   想换回原桌面：系统设置 → 应用 → 默认应用 → 主屏幕应用。

## 开启窗口化（freeform，可选）

自由窗口是系统能力，多数手机默认关闭。用 ADB 或 Shizuku 执行：

```bash
settings put global enable_freeform_support 1
```

执行后重启本启动器再点任务栏的窗口化开关。部分 ROM 阉割了 freeform，
即使开启也可能无法窗口化，此时应用仍会以全屏启动（这是系统限制，非本应用问题）。

## 已知限制

- 第三方 App 的窗口化取决于系统 freeform 支持，非三星设备无法完整复刻 DeX 的多窗口管理。
- 出于安全，本启动器无法下拉系统通知栏（需要系统级权限）。

## 目录结构

```
app/src/main/java/com/dexlauncher/
├── MainActivity.kt          # 入口
├── data/                    # 应用查询与偏好持久化
├── window/                  # 自由窗口能力
└── ui/                      # Compose 界面与主题
```
