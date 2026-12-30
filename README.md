# 文石黑白反转（BOOX Invert）

面向 Android / 文石墨水屏设备的中文辅助工具。

## 当前版本
- 中文界面
- 读取 Android 全局颜色反转状态
- 尝试切换系统全局颜色反转
- 快捷打开系统无障碍设置
- 提供 Windows ADB 授权说明

## 重要兼容性说明
应用通过 Android Secure Settings 中的 `accessibility_display_inversion_enabled` 设置键尝试控制系统反色。普通应用安装后没有写入该设置的权限，需要通过 ADB 授权：

```bash
adb shell pm grant cn.aftd.booxinvert android.permission.WRITE_SECURE_SETTINGS
```

不同 Android 版本及文石固件可能使用不同实现或限制此设置键。若系统拒绝写入，请通过系统设置手动开启“颜色反转”。本项目不声称已在所有 BOOX 型号上验证。

## 编译
使用 Android Studio 打开项目根目录，安装 Android SDK 35 和 JDK 17，然后执行：

```bash
gradle :app:assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`

## 自动编译
推送到 main 分支后，GitHub Actions 自动构建 Debug APK 并上传为工作流制品。
