# AutoStop Timer

一个**纯本地**的 Android 应用：给某个应用设一个倒计时，到点后自动对它执行 `am force-stop`。适合睡前听 ASMR、听歌、挂直播，听着听着睡着了也不用担心 App 跑一整晚耗电发热。

- 无网络、无分析、无广告、不收集任何用户数据。
- 数据全部存在本机 SQLite，不上传任何地方。
- 不依赖任何云服务或账号。
- 不做常驻清理工具；仅在存在未完成定时任务时启用低打扰前台守护通知。

## 应用截图

<p align="center">
  <img src="https://cdn.nodeimage.com/i/YmA0hWaN29kEHUhFaDzum5825PxojFPC.webp" alt="AutoStop Timer 首页与任务界面截图" width="42%" />
  <img src="https://cdn.nodeimage.com/i/qLn65nYGewsYmmHnfb7T8FXZF9qar4Bz.webp" alt="AutoStop Timer 可靠性与保活设置截图" width="42%" />
</p>

## 适合场景

- 睡前听 ASMR / 音乐 / 播客，到点自动停止目标 App。
- 挂直播当背景音，睡着后自动停掉。
- 给短视频、游戏等容易沉迷的 App 加一个“到点就停”的限制。
- 对明确知道用途的系统组件设置临时停止任务，例如蓝牙相关包（需谨慎）。

## 工作原理

任务通过 `AlarmManager` 调度，到点由 `BroadcastReceiver` 唤醒任务守护服务，在前台服务窗口内对目标包名执行 `am force-stop <package>`。有未完成任务时会显示低打扰守护通知，任务完成或删除后自动收起；`WorkManager` 会周期性巡检并补偿可能漏触发的任务。

### 执行器优先级

`am force-stop` 属于系统级特权命令，普通应用 UID 无法直接执行，需要特权来源。本应用按以下优先级选择执行器：

| 优先级 | 执行器 | 说明 |
| --- | --- | --- |
| 1 | **Root** | 设备已 Root，通过 `su -c am force-stop` 执行。 |
| 2 | **Shizuku** | 已安装并运行 [Shizuku](https://shizuku.rikka.app/) 且授权本应用，通过 Shizuku 授权进程执行。 |
| 3 | **无权限** | 上述都不可用时，任务无法执行，会标记为失败。 |

## 功能

- 选择已安装应用作为目标，支持搜索应用名 / 包名。
- 支持 **全部 / 用户应用 / 系统应用** 筛选，可选择部分没有桌面入口的系统包。
- 设置倒计时时长：秒 / 分钟 / 小时。
- 首页和创建页显示最近选择的应用，常用目标不用每次重新搜索。
- 首页突出显示下一次即将自动停止的任务和剩余时间。
- 两个动作开关：执行 `force-stop`、停止后发送通知。
- 任务列表查看状态：等待 / 执行中 / 完成 / 失败 / 取消。
- 设置页可切换多套柔和低饱和主题色。
- 日志收纳为设置页的二级界面，可查看执行日志与诊断日志。
- 设置页包含关于卡片，显示应用说明、版本号和仓库链接。
- 可靠性与保活页可检查通知、精确闹钟、电池无限制，并提供厂商后台设置入口。
- 支持按用户偏好隐藏最近任务卡片，降低误滑清理概率。
- 有未完成任务时启用低打扰前台守护通知；任务完成、取消或删除后自动收起。
- 开机后自动恢复未触发的任务并重新调度，WorkManager 周期巡检补偿漏触发。

> 停止系统应用可能影响蓝牙、通知、设置或其他系统功能，请只对自己明确了解的包使用。

## 当前版本

`0.5.6`

### 最近更新

- `0.5.6`：新增任务窗口前台守护服务；新增可靠性与保活设置页；支持通知/精确闹钟/电池无限制引导；新增 WorkManager 补偿巡检；新增隐藏最近任务卡片开关；优化任务完成、取消、删除后的守护通知收起速度。
- `0.5.5`：设置页二级日志支持系统返回键逐级返回；返回按钮改为图标样式。
- `0.5.4`：主题色恢复在设置页主界面展示；设置子页面增加轻微切换动画；关于里的 GitHub 链接可点击打开。
- `0.5.3`：设置页整理为入口列表，日志改为二级页面，移除重复的系统服务卡片。
- `0.5.2`：修复顶部胶囊提示收起时先缩成圆点的问题；创建任务成功后自动跳转任务页。
- `0.5.1`：替换底部原生 Snackbar 为顶部居中胶囊提示；任务列表去掉已完成状态的重复文案。
- `0.5.0`：优化最近选择卡片宽度与省略显示；任务列表显示目标 App 图标；状态标签更清晰；合并为“删除任务”单一操作。
- `0.4.0`：首页/创建页新增最近选择快捷入口；首页新增下一任务倒计时提示。
- `0.3.2`：设置页新增关于卡片，显示应用说明、版本号与 GitHub 仓库链接。
- `0.3.1`：应用选择列表纳入系统应用，并提供全部 / 用户应用 / 系统应用筛选。
- `0.3.0`：新增柔和主题色预设；新增设置页；日志移入设置页并作为二级页面查看。
- `0.2.0`：移除 ADB 执行器；优化应用列表缓存；开启 release 瘦身构建。

## 构建

要求：JDK 8+、Android SDK（compileSdk 34）、Gradle wrapper 已附带。

```bash
gradlew.bat assembleDebug      # Windows debug
./gradlew assembleDebug         # macOS / Linux debug
```

Debug APK：

```text
app/build/outputs/apk/debug/app-debug.apk
```

Release APK：

```bash
gradlew.bat assembleRelease
```

```text
app/build/outputs/apk/release/app-release.apk
```

安装到已连接设备：

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

> minSdk 26，targetSdk 34，versionName `0.5.6`。

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- Compose BOM `2022.10.00`，Kotlin 1.7.20，Compiler Extension `1.3.2`
- MVVM（`MainViewModel` + Compose 状态）
- 本地 SQLite（自定义 `SQLiteOpenHelper`，无 Room）
- `AlarmManager` + `BroadcastReceiver` + 前台服务任务窗口调度
- `WorkManager` 周期巡检补偿
- Shizuku `api` / `provider` `13.1.5`

## 项目结构

```
app/src/main/java/com/vexeno/autostoptimer/
├─ AutoStopTimerApp.kt          # Application 入口
├─ MainActivity.kt              # Compose 入口
├─ app/                         # AppContainer、调试日志、主题偏好存储
├─ domain/                      # 接口与模型（CommandExecutor、ExecResult、StopTask...）
├─ executor/                    # 执行器实现（Root / Shizuku / Resolver / ShellRunner）
├─ scheduler/                   # AlarmManager 调度、任务执行管理、WorkManager 补偿巡检
├─ receiver/                    # 触发接收器、开机恢复
├─ data/                        # SQLite 仓库与 DBHelper
└─ presentation/                # Compose UI、ViewModel 与主题预设
```

## 隐私

- 全程离线运行，不发起任何网络请求。
- 不含任何分析、广告、遥测 SDK。
- 应用列表、任务、日志仅存于本机应用私有目录。
