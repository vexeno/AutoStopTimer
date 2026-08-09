# AutoStop Timer

一个**纯本地**的 Android 应用：给某个应用设一个倒计时，到点后自动对它执行 `am force-stop`，用来给容易让人沉迷的 App（短视频、游戏…）加一个“到点就停”的物理约束。

- 无网络、无分析、无广告、不收集任何用户数据。
- 数据全部存在本机 SQLite，不上传任何地方。
- 不依赖任何云服务或账号。

## 工作原理

任务通过 `AlarmManager` 调度，到点由 `BroadcastReceiver` 唤醒，在后台对目标包名执行 `am force-stop <package>`。App 执行完立即退出，不做常驻前台服务。

### 执行器优先级

`am force-stop` 属于系统级特权命令，普通应用 UID 无法直接执行，需要特权来源。本应用按以下优先级选择执行器：

| 优先级 | 执行器 | 说明 |
| --- | --- | --- |
| 1 | **Root** | 设备已 Root，通过 `su -c am force-stop` 执行。 |
| 2 | **Shizuku** | 已安装并运行 [Shizuku](https://shizuku.rikka.app/) 且授权本应用，通过 Shizuku 授权进程执行。 |
| 3 | **ADB（仅 shell UID）** | 仅当本应用以 **shell UID（2000）** 运行时可用，直接执行 `am force-stop`。普通安装环境不可用。 |
| 4 | **无权限** | 上述都不可用时，任务无法执行，会标记为失败。 |

> 关于「ADB 模式」：它**不是**「电脑连手机 adb 远程停 App」。那种方式执行命令的是手机上的 adb daemon（shell 身份），需要电脑一直插着在线，无法做到手机本地无人值守。本应用的 ADB 分支只针对极少数“应用以 shell 身份运行”的环境做诚实保留；普通设备实际靠 **Root 或 Shizuku** 驱动 force-stop —— 而这俩本质上就是“把 shell 特权搬进手机本机、可无人值守”，等价于你想达到的效果。

### 功能

- 选择已安装应用作为目标，设置时长（秒/分钟/小时）与倒计时触发时间。
- 两个动作开关：执行 `force-stop`、停止后发送通知。
- 任务列表查看状态（等待/执行中/完成/失败/取消）。
- 执行日志页查看每次执行的实际命令、输出与失败原因。
- 开机后自动恢复未触发的任务并重新调度。

## 构建

要求：JDK 8+、Android SDK（compileSdk 34）、Gradle wrapper 已附带。

```bash
gradlew.bat assembleDebug      # Windows
./gradlew assembleDebug         # macOS / Linux
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

安装到已连接设备：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> minSdk 26，targetSdk 34，versionName `0.1.0`。

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- Compose BOM `2022.10.00`，Kotlin 1.7.20，Compiler Extension `1.3.2`
- MVVM（`MainViewModel` + Compose 状态）
- 本地 SQLite（自定义 `SQLiteOpenHelper`，无 Room）
- `AlarmManager` + `BroadcastReceiver` 调度
- Shizuku `api` / `provider` `13.1.5`

## 项目结构

```
app/src/main/java/com/vexeno/autostoptimer/
├─ AutoStopTimerApp.kt          # Application 入口
├─ MainActivity.kt              # Compose 入口
├─ app/                         # AppContainer、调试日志
├─ domain/                      # 接口与模型（CommandExecutor、ExecResult、StopTask...）
├─ executor/                    # 执行器实现（Root / Shizuku / Adb / Resolver / ShellRunner）
├─ scheduler/                   # AlarmManager 调度与任务执行管理
├─ receiver/                    # 触发接收器、开机恢复
├─ data/                        # SQLite 仓库与 DBHelper
└─ presentation/                # Compose UI 与 ViewModel、主题
```

## 隐私

- 全程离线运行，不发起任何网络请求。
- 不含任何分析、广告、遥测 SDK。
- 应用列表、任务、日志仅存于本机应用私有目录。
