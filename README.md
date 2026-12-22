# Android Device IP Labels

Android Device IP Labels 是一个 Android Studio 插件，用于在设备选择器中显示 ADB TCP/IP 设备的完整地址，包括 IP 地址和端口。

## 界面预览

| 插件启用前 | 插件启用后 |
| :---: | :---: |
| ![插件启用前的设备选择器](imgs/device-selector-before.png) | ![插件启用后的设备选择器](imgs/device-selector-after.png) |

## 功能

- 在 Android Studio 顶部的当前设备标签中显示设备 IP 和端口。
- 在设备选择弹窗中显示设备 IP 和端口。
- 支持 `192.168.1.100:5555` 形式的 ADB TCP/IP 设备地址。
- USB 连接设备保持 Android Studio 默认标签。
- 支持 Android Studio 设备选择菜单中的嵌套菜单。

显示效果示例：

```text
Pixel 8 [192.168.1.100:5555]
```

## 兼容性

- 插件版本：`1.0.0`
- 插件 ID：`com.guodong.android.stuido.deviceiplabels`
- 当前构建版本：Android Studio `2026.2.3`
- Android Studio 构建号：`262.10968.63`
- 最低构建号：`262.10968.63`

插件依赖 Android Studio 内部 API，升级 Android Studio 后可能需要同步更新构建依赖和适配代码。

## 安装

1. 下载 `studio-device-ip-labels-plugin-1.0.0.jar`。
2. 打开 Android Studio。
3. 进入 `Settings` > `Plugins`。
4. 点击插件页面顶部的齿轮按钮。
5. 选择 `Install Plugin from Disk...`。
6. 选择下载的 JAR 文件并重启 Android Studio。

## 构建

### 环境要求

- JDK 21，用于启动 Gradle。
- Android Studio，提供平台 API JAR 和 Java 25 编译器。

构建脚本默认使用以下 Android Studio 目录：

```text
D:/JetBrainsToolbox/Android Studio
```

如果 Android Studio 安装在其他位置，可以通过 Gradle 属性指定：

```text
androidStudioHome=/path/to/Android Studio
```

### Windows

```powershell
.\gradlew.bat jar
```

指定 Android Studio 目录：

```powershell
.\gradlew.bat -PandroidStudioHome="D:\JetBrainsToolbox\Android Studio" jar
```

### Linux 和 macOS

```bash
./gradlew jar
```

指定 Android Studio 目录：

```bash
./gradlew -PandroidStudioHome="/opt/android-studio" jar
```

构建产物：

```text
build/libs/studio-device-ip-labels-plugin-1.0.0.jar
```

## 项目结构

```text
.
├── src/main/java/com/guodong/android/stuido/deviceip
│   ├── DeviceIpComboBoxAction.java
│   └── DeviceIpPluginInstaller.java
├── src/main/resources/META-INF/plugin.xml
├── build.gradle.kts
├── gradle/wrapper
├── gradlew
└── gradlew.bat
```

## 实现说明

插件在项目启动后替换 Android Studio 的设备选择器动作，并代理原设备选择器的更新、弹窗和动作执行逻辑。对于序列号符合 IPv4 或 `IPv4:端口` 格式的设备，插件会保留完整地址并更新设备标签。

插件使用 Android Studio 内部 API，相关实现可能随 Android Studio 版本变化而需要调整。

## 许可证

本项目使用 [Apache License 2.0](LICENSE)。
